package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.Date;

public record ErrorDto(
        String message,
        String error,
        int status,
        Date fecha
) {
}
