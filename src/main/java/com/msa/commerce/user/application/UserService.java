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
        // 사용자 중복 체크
        if (userRepository.existsByEmail(dto.email())) throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);

        // 유저 객체 생성 및 저장
        User user = User.builder()
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password()))
                .name(dto.name())
                .phone(dto.phone())
                .build();
        return UserRegisterResponse.from(userRepository.save(user));
    }
}
