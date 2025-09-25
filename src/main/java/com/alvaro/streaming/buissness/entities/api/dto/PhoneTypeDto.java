package com.alvaro.streaming.buissness.entities.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PhoneTypeDto(
        //Long id,
        @NotBlank(message = "Código es Requerido")
        String code,
        //@NotBlank(message = "Código es Requerido")
        String name
) {}
