package com.alvaro.streaming.buissness.entities.api.dto;

public record PhoneDto(
        Long id,
        String number,
        PhoneTypeDto type){}
