package com.mysticalshop.catalog_service.model.reference;

public enum ProductStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    public String getName() {
        return name();
    }
}
