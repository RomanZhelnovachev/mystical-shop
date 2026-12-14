package com.mysticalshop.auth_service.dto.response;

import java.time.Instant;

public record AuthResponse(

        Long userId,

        String email,

        String accessToken,

        String refreshToken,

        Instant accessTokenExpiresAt
) {}
