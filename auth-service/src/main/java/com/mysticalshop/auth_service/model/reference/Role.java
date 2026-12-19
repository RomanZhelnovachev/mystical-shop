package com.mysticalshop.auth_service.model.reference;

public enum Role {

    USER,
    ADMIN;

    public String getName() {
        return name();
    }
}
