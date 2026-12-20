package com.mysticalshop.catalog_service.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ChangePriceRequest(

        @NotNull
        @Positive
        Long id,

        @NotNull
        @Positive
        BigDecimal price
) {}
