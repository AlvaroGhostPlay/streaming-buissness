package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;

public record ClientUpdateReq(
        Long id,
        String name,
        String lastname,
        String email,
        List<PhoneReq> phones
){}
