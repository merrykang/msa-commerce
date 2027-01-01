package com.msa.commerce.user.application;

import com.msa.commerce.common.config.JwtProperties;
import com.msa.commerce.common.exception.BusinessException;
import com.msa.commerce.common.exception.ErrorCode;
import com.msa.commerce.common.security.JwtTokenProvider;
import com.msa.commerce.user.api.dto.AuthLoginRequest;
import com.msa.commerce.user.api.dto.AuthLoginResponse;
import com.msa.commerce.user.api.dto.AuthReissueRequest;
import com.msa.commerce.user.domain.RefreshToken;
import com.msa.commerce.user.domain.RefreshTokenRepository;
import com.msa.commerce.user.domain.User;
import com.msa.commerce.user.domain.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Spy  PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // 해시가 실제로 돌아야 의미 있어서 진짜 사용
    @Mock JwtTokenProvider jwtTokenProvider;

    AuthService authService;

    @BeforeEach
    void setUp() {
        // JwtProperties는 불변 record라 mock 대신 진짜 값으로 충분
        JwtProperties jwtProperties = new JwtProperties("test-secret", Duration.ofMinutes(30), Duration.ofDays(14));
        authService = new AuthService(userRepository, refreshTokenRepository, passwordEncoder, jwtTokenProvider, jwtProperties);
    }

    private User user(String rawPassword) {
        User user = User.builder()
                .email("a@b.com")
                .password(passwordEncoder.encode(rawPassword))
                .name("김민지")
                .phone("010-1234-5678")
                .build();
        ReflectionTestUtils.setField(user, "id", 1L); // id는 JPA가 채우는 값이라 테스트에서만 주입
        return user;
    }

    @Test
    void 로그인_성공시_실패카운트_리셋되고_refresh는_해시로_저장() {
        User user = user("sparta123!");
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));
        given(refreshTokenRepository.save(any(RefreshToken.class))).willAnswer(inv -> inv.getArgument(0));
        given(jwtTokenProvider.createAccessToken(anyLong(), anyString())).willReturn("access-token");

        AuthLoginResponse response = authService.login(new AuthLoginRequest("a@b.com", "sparta123!"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(user.getFailedLoginCount()).isZero();

        var captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken savedToken = captor.getValue();
        assertThat(savedToken.getTokenHash()).isNotEqualTo(response.refreshToken()); // 원문 저장 금지
        assertThat(savedToken.getTokenHash()).hasSize(64);                           // SHA-256 hex = 정확히 64자
    }

    @Test
    void 비밀번호_틀리면_401이고_실패카운트가_증가한다() {
        User user = user("sparta123!");
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new AuthLoginRequest("a@b.com", "wrong-pw!1")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.LOGIN_FAILED);

        assertThat(user.getFailedLoginCount()).isEqualTo(1);
        verify(refreshTokenRepository, never()).save(any()); // 실패 경로에선 토큰이 절대 발급되면 안 됨
    }

    @Test
    void 없는_이메일도_비밀번호_틀림과_같은_401이다() { // 계정 열거 방지: 두 실패가 구분 불가해야 함
        given(userRepository.findByEmail("ghost@b.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new AuthLoginRequest("ghost@b.com", "sparta123!")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.LOGIN_FAILED);
    }

    @Test
    void 연속_5회_실패하면_잠기고_이후엔_비밀번호가_맞아도_423이다() {
        User user = user("sparta123!");
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));
        AuthLoginRequest wrong = new AuthLoginRequest("a@b.com", "wrong-pw!1");

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> authService.login(wrong)).isInstanceOf(BusinessException.class);
        }
        assertThat(user.isLocked()).isTrue();

        assertThatThrownBy(() -> authService.login(new AuthLoginRequest("a@b.com", "sparta123!")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.LOGIN_LOCKED);
    }

    @Test
    void reissue_성공시_옛_토큰은_폐기되고_새_토큰이_저장된다() { // Rotation 검증
        RefreshToken oldToken = RefreshToken.builder()
                .userId(1L)
                .tokenHash("old-hash")
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.of(oldToken));
        given(userRepository.findById(1L)).willReturn(Optional.of(user("sparta123!")));
        given(refreshTokenRepository.save(any(RefreshToken.class))).willAnswer(inv -> inv.getArgument(0));
        given(jwtTokenProvider.createAccessToken(anyLong(), anyString())).willReturn("access-token");

        AuthLoginResponse response = authService.reissue(new AuthReissueRequest("old-raw-token"));

        assertThat(oldToken.getRevokedAt()).isNotNull(); // 사용한 토큰은 폐기됐다

        var captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertThat(captor.getValue().getTokenHash()).isNotEqualTo("old-hash"); // 새 토큰이 저장됐다
        assertThat(response.refreshToken()).isNotEqualTo("old-raw-token");     // 응답도 새 토큰이다
    }

    @Test
    void 폐기된_토큰으로_reissue하면_401이다() {
        RefreshToken revoked = RefreshToken.builder()
                .userId(1L)
                .tokenHash("old-hash")
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();
        revoked.revoke();
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.of(revoked));

        assertThatThrownBy(() -> authService.reissue(new AuthReissueRequest("old-raw-token")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
    }
}
