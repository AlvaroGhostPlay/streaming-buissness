package com.alvaro.streaming.buissness.entities.api.dto;

public record ClientProductDto(
        Long clientId,
        String name,
        String lastname,
        String email,
        ProductDto product
) {
}
