package com.msa.commerce.user.api.dto;

import jakarta.validation.constraints.NotEmpty;

public record AuthReissueRequest(@NotEmpty String refreshToken) {
}
