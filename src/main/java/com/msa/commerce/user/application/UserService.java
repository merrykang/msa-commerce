package com.msa.commerce.user.application;

import com.msa.commerce.common.exception.BusinessException;
import com.msa.commerce.common.exception.ErrorCode;
import com.msa.commerce.user.api.dto.UserRegisterRequest;
import com.msa.commerce.user.api.dto.UserRegisterResponse;
import com.msa.commerce.user.domain.User;
import com.msa.commerce.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserRegisterResponse registerUser(UserRegisterRequest dto) {
        // 동시 가입 레이스는 해당 검사를 통과할 수 있음. 이 경우 DB의 unique 제약이 최후 방어선
        if (userRepository.existsByEmail(dto.email())) throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);

        User user = User.builder()
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password()))
                .name(dto.name())
                .phone(dto.phone())
                .build();
        return UserRegisterResponse.from(userRepository.save(user));
    }
}