package com.alvaro.streaming.buissness.entities.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContactEmail(
        @NotNull
        @NotBlank(message = "El nombre es requerido")
        String name,
        @NotNull
        @NotBlank(message = "El teléfono es requerido")
        String phone,
        @NotNull
        @Email(message = "Formato incorrecto de correo electronico")
        @NotBlank(message = "El correo es requerido")
        String email,
        @NotNull
        @NotBlank(message = "El mensaje es requerido")
        String message
) {
}
