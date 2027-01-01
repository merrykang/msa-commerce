package com.msa.commerce.user.api.dto;

public record AuthLoginResponse(String accessToken, String refreshToken, Long userId, String role) {
}
