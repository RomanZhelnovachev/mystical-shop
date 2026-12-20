package com.mysticalshop.catalog_service.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.Set;

@Builder
public record ProductDto(

        String article,

        String name,

        String description,

        String category,

        BigDecimal price,

        Set<String> imagePaths,

        String status,

        Boolean inStock
) {}
