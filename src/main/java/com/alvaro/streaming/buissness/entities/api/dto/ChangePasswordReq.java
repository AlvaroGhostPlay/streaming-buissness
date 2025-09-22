package com.alvaro.streaming.buissness.entities.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordReq(
        @NotBlank String username,
        @NotBlank String oldPassword,
        @NotBlank String newPassword
) {
}
