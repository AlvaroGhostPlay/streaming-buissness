package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record UserCreateReq(
        String name,
        String lastname,
        String username,
        String password,
        String email,
        Set<String> roles, // ej. ["USER","ADMIN"]
        List<PhoneReq> phones
){}
