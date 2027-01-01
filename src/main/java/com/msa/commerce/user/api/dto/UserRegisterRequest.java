package com.msa.commerce.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest (
    @Email
    @NotBlank
    @Size(max=100)  // @Size 로 DB 에러(500) 대신 400 에러로 거절하여 에러 책임 명시
    String email,

    @NotBlank
    @Size(max=100)
    String password,

    @NotBlank
    @Size(max=50)
    String name,

    @NotBlank
    @Size(max=20)
    String phone
) {}
