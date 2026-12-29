package com.msa.commerce.user.application;

import com.msa.commerce.common.exception.BusinessException;
import com.msa.commerce.common.exception.ErrorCode;
import com.msa.commerce.user.api.dto.UserRegisterRequest;
import com.msa.commerce.user.domain.User;
import com.msa.commerce.user.domain.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    UserRepository userRepository;
    @Spy
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @InjectMocks
    UserService userService;

    @Test
    void 회원가입_성공_비밀번호는_해시로_저장() {
        var request = new UserRegisterRequest("a@b.com", "sparta123!", "김민지", "010-1234-5678");
        given(userRepository.existsByEmail("a@b.com")).willReturn(false);
        given(userRepository.save(any(User.class))).willAnswer(inv -> inv.getArgument(0));
        userService.registerUser(request);
        var captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isNotEqualTo("sparta123!");
    }

    @Test
    void 중복_이메일이면_409_예외() {
        given(userRepository.existsByEmail("a@b.com")).willReturn(true);
        var request = new UserRegisterRequest("a@b.com", "sparta123!", "김민지", "010-1234-5678");
        assertThatThrownBy(() -> userService.registerUser(request))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.DUPLICATE_EMAIL);
    }

}
