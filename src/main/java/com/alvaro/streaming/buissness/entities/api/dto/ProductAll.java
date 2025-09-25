package com.alvaro.streaming.buissness.entities.api.dto;

import java.time.LocalDate;

public record ProductAll(
        Long clientId,
        String name,
        String lastname,
        String email,
        Long idCorr,
        Long productId,
        String productName,
        Double price,
        LocalDate renewedAt,
        LocalDate expiresAt

) {
}
