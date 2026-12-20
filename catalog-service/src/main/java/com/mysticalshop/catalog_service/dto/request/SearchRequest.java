package com.mysticalshop.catalog_service.dto.request;

import com.mysticalshop.catalog_service.model.reference.ProductCategory;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SearchRequest(

        @Size(max = 32)
        ProductCategory category,

        BigDecimal priceTo,

        BigDecimal priceFrom,

        Boolean inStock,

        Boolean hasImage

) {}
