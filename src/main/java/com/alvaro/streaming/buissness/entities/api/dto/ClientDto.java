package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;

public record ClientDto(
        Long id,
        String name,
        String lastname,
        String email,
        List<PhoneDto> phones
) {}
