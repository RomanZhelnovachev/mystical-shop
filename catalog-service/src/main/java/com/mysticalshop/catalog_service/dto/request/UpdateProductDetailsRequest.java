package com.mysticalshop.catalog_service.dto.request;

import com.mysticalshop.catalog_service.model.reference.ProductCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateProductDetailsRequest(

        @NotNull
        @Positive
        Long id,

        @NotBlank
        @Size(max = 200)
        String name,

        @Size(max = 4000)
        String description,

        @Size(max = 32)
        ProductCategory category
) {}
