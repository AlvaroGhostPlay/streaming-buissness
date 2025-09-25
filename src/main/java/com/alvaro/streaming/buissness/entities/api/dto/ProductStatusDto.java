package com.alvaro.streaming.buissness.entities.api.dto;

import java.time.LocalDate;

public record ProductStatusDto(
        Long productId,
        String productName,
        Double price,
        LocalDate renewedAt,
        LocalDate expiresAt,
        String tag, // SIN_PRODUCTO | VENCIDO | VENCE_HOY | ACTIVO (o POR_VENCER si quieres)
        Long days
) {}