package com.alvaro.streaming.buissness.entities.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record PhoneDto(
        Long id,
        @NotBlank(message = "Número de teléfono es requerido")
        String number,
        @Valid
        @NotEmpty(message = "Tipo de teléfono es requerido")
        PhoneTypeDto type){}
