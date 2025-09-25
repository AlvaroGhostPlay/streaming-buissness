package com.alvaro.streaming.buissness.entities.api.dto;

import java.time.LocalDate;

public record ProductDto(
        Long idCorr,
        Long productId,
        String productName,
        Double price,
        LocalDate renewedAt,
        LocalDate expiresAt
) {
}
