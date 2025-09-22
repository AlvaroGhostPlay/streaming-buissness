package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;
import java.util.Set;

public record ClientCreateReq(
        String name,
        String lastname,
        String email,
        List<PhoneReq> phones
) {}
