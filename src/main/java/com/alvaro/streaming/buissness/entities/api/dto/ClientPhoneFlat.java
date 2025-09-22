package com.alvaro.streaming.buissness.entities.api.dto;

public record ClientPhoneFlat(
        Long clientId,
        String name,
        String lastname,
        String email,
        Long phoneId,
        String number,
        String typeCode,
        String typeName
) {}