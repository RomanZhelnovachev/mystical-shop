package com.mysticalshop.auth_service.service;

import com.mysticalshop.auth_service.dto.response.TokenResponse;
import com.mysticalshop.auth_service.model.UserAccount;

public interface TokenService {

  TokenResponse saveRefreshTokenByUser(UserAccount user);

  TokenResponse refreshTokens(String rawRefreshToken);

    void revokeRefreshToken(String rawRefreshToken);

    void revokeAllRefreshTokensForUser(Long userId);
}
