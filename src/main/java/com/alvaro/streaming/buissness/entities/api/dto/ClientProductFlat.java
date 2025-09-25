package com.alvaro.streaming.buissness.entities.api.dto;

import java.time.LocalDate;

public record ClientProductFlat(
        Long clientId,
        String name,
        String lastname,
        String email,
        Long productId,
        String productName,
        Double price,
        LocalDate renewedAt,
        LocalDate expiresAt
) {}