package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;

public record ClientStatusDto(
        Long clientId,
        String name,
        String lastname,
        String email,
        List<ProductStatusDto> products,
        List<PhoneDto> phones
) {
}
