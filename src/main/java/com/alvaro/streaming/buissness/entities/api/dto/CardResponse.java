package com.alvaro.streaming.buissness.entities.api.dto;

public record CardResponse(
        Long id,
        ProductDtoResp product,
        String image
) {
}
