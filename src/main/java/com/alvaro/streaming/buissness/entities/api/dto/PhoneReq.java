package com.alvaro.streaming.buissness.entities.api.dto;

public record PhoneReq(
        String number,
        Long id,
        PhoneTypeDto type
) {}
