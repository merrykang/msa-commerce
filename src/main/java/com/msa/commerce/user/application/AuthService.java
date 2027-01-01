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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    // 인증 실패 예외가 발생해도 실패 카운트 증가는 커밋되어야 하므로 롤백 대상에서 제외
    @Transactional(noRollbackFor = BusinessException.class)
    public AuthLoginResponse login(AuthLoginRequest dto) {
        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));  // 보안 공격 대비하여 틀린 원인을 알려주지 않음

        if (user.isLocked()) throw new BusinessException(ErrorCode.LOGIN_LOCKED, user.remainingLockMessage());

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            user.recordLoginFailure();  // count+1, 5회면 locked_until = now+10분
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        user.resetLoginFailure();  // 성공 시 count=0, locked_until=null

        return generateLoginResponse(user);
    }

    @Transactional
    public AuthLoginResponse reissue(AuthReissueRequest dto) {
        RefreshToken saved = refreshTokenRepository.findByTokenHash(sha256(dto.refreshToken()))
                .filter(RefreshToken::isUsable)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));
        saved.revoke();  // 사용한 토큰은 폐기
        User user = userRepository.findById(saved.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));

        return generateLoginResponse(user);
    }

    @Transactional
    public void logout(AuthReissueRequest dto) {
        refreshTokenRepository.findByTokenHash(sha256(dto.refreshToken()))
                .filter(RefreshToken::isUsable)
                .ifPresent(RefreshToken::revoke);
    }

    /**
     * 유틸 메서드
     */
    private AuthLoginResponse generateLoginResponse(User user) {
        String newRefreshToken = generateRefreshToken();
        refreshTokenRepository.save(RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(sha256(newRefreshToken))
                .expiresAt(LocalDateTime.now().plus(jwtProperties.refreshTokenValidity()))
                .build());
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getRole().name());
        return new AuthLoginResponse(accessToken, newRefreshToken, user.getId(), user.getRole().name());
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch(NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
