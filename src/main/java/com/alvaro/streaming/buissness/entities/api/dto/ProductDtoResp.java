package com.alvaro.streaming.buissness.entities.api.dto;

public record ProductDtoResp(
        Long id,
        String productName,
        Long price
) {
}
