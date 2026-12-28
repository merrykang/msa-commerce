package com.msa.commerce.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest (
    @Email
    @NotBlank
    @Size(max=100)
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
