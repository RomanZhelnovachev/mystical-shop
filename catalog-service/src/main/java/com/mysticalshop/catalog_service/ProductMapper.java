package com.mysticalshop.catalog_service;

import com.mysticalshop.catalog_service.dto.response.ProductDto;
import com.mysticalshop.catalog_service.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDto toProductDto(Product product) {
        return ProductDto.builder()
                .article(product.getArticle())
                .name(product.getName())
                .description(product.getDescription())
                .category(product.getCategory().getName())
                .price(product.getPrice())
                .imagePaths(product.getImagePaths())
                .status(product.getStatus().getName())
                .inStock(product.isInStock())
                .build();
    }
}
