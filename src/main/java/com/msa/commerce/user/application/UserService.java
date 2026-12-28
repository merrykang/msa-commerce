package com.msa.commerce.user.application;

import com.msa.commerce.user.api.dto.UserRegisterRequest;
import com.msa.commerce.user.api.dto.UserRegisterResponse;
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
        // 유저 객체 생성
    }
}
