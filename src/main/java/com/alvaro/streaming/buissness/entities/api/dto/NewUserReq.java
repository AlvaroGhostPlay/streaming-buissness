package com.alvaro.streaming.buissness.entities.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record NewUserReq(
        @NotBlank(message = "Primer Nombre es requerido")
        String name1,
        @NotBlank(message = "Segundo Nombre es requerido")
        String name2,
        @NotBlank(message = "Primer Apellido es requerido")
        String lastname1,
        @NotBlank(message = "Segundo Apellido es requerido")
        String lastname2,
        @Valid
        @NotEmpty(message = "Teléfono/s es requerido")
        PhoneDto[] phones,
        @NotBlank(message = "Email es requerido")
        String email
) {
}
