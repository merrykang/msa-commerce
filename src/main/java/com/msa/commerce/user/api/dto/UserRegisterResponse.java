package com.msa.commerce.user.api.dto;

import com.msa.commerce.user.domain.User;
import lombok.Getter;

import java.time.LocalDateTime;


public record UserRegisterResponse(Long userId, String email, String name, String role, LocalDateTime createdAt) {
    public static UserRegisterResponse from(User user) {
        return new UserRegisterResponse(user.getId(), user.getEmail(), user.getName(), user.getRole().name(), user.getCreatedAt());
    }
}
