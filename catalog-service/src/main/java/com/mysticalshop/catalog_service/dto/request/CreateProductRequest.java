package com.mysticalshop.catalog_service.dto.request;

import com.mysticalshop.catalog_service.model.reference.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record CreateProductRequest(

        @NotBlank
        @Size(max = 64)
        String article,

        @NotBlank
        @Size(max = 200)
        String name,

        @Size(max = 4000)
        String description,

        @NotNull
        @Size(max = 32)
        ProductCategory category,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal price,

        Set<String> imagePaths
) {}
