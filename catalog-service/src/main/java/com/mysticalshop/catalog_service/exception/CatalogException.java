package com.mysticalshop.catalog_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CatalogException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public CatalogException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
