package com.alvaro.streaming.buissness.entities.api.dto;

public record ProductDtoReq(
        Long clientId,
        Long productId,
        Long idCorr,
        Long months,
        String namePrtoduct
        //LocalDate dateExp
) {
}
