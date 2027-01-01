package com.msa.commerce.user.api;

import com.msa.commerce.common.response.ApiResponse;
import com.msa.commerce.user.api.dto.AuthLoginRequest;
import com.msa.commerce.user.api.dto.AuthLoginResponse;
import com.msa.commerce.user.api.dto.AuthReissueRequest;
import com.msa.commerce.user.application.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest authLoginRequest) {
        return ApiResponse.ok(authService.login(authLoginRequest));
    }

    @PostMapping("/reissue")
    public ApiResponse<AuthLoginResponse> reissue(@Valid @RequestBody AuthReissueRequest dto) {
        return ApiResponse.ok(authService.reissue(dto));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid AuthReissueRequest dto) {
        authService.logout(dto);
        return ApiResponse.ok(null);
    }
}
