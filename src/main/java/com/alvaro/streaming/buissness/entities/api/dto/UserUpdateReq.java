package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;
import java.util.Set;

public record UserUpdateReq (
        Long id,
        String username,
        String email,
        Set<String> roles,
        List<PhoneReq> phones
){}
