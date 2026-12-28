package com.msa.commerce.user.api;

import com.msa.commerce.common.response.ApiResponse;
import com.msa.commerce.user.api.dto.UserRegisterRequest;
import com.msa.commerce.user.api.dto.UserRegisterResponse;
import com.msa.commerce.user.application.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserRegisterResponse> registerUser(@Valid @RequestBody UserRegisterRequest dto) {
        //TODO: 추후 보다 강한 통일성(ResponseEntity) 쓰고 싶은지 판단할 것
        return ApiResponse.ok(userService.registerUser(dto));
    }
}
