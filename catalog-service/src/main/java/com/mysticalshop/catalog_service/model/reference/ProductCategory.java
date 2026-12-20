package com.mysticalshop.catalog_service.model.reference;

public enum ProductCategory {
    TAROT,
    CRYSTALS,
    AMULETS,
    CANDLES,
    INCENSE,
    BOOKS,
    DECOR,
    OTHER;

    public String getName() {
        return name();
    }
}
