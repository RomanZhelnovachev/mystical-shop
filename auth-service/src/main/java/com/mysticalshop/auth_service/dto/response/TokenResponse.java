package com.mysticalshop.auth_service.dto.response;

import java.time.Instant;

public record TokenResponse(

        Long userId,

        String accessToken,

        String refreshToken,

        Instant accessExpiresAt,

        Instant refreshExpiresAt
) {}
