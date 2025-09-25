package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.Set;

public record UserCreateReq(
        String username,
        String password,
        ClientDto client,
        Set<String> roles// ej. ["USER","ADMIN"]
){}
