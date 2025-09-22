package com.alvaro.streaming.buissness.entities.api.dto;


import java.util.List;

public record ProductClientAndPhone(
        ClientProductDto ClientProduct,
        List<PhoneAndType> phones
) {
}
