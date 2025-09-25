package com.alvaro.streaming.buissness.entities.api.dto;

import java.util.Set;

public record UserDto (
        Long id,
        String username,
        Set<String> roles, // solo nombres (no exponemos entidad Role)
        ClientDto client
 ){}
