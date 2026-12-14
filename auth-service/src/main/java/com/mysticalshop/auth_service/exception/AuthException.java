package com.mysticalshop.auth_service.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
@RequiredArgsConstructor
@Getter
public class AuthException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final String message;
}
