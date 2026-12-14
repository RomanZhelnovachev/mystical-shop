package com.mysticalshop.auth_service.service.impl;

import com.mysticalshop.auth_service.config.JwtProperties;
import com.mysticalshop.auth_service.dto.response.TokenResponse;
import com.mysticalshop.auth_service.exception.TokenException;
import com.mysticalshop.auth_service.model.RefreshToken;
import com.mysticalshop.auth_service.model.UserAccount;
import com.mysticalshop.auth_service.repository.RefreshTokenRepository;
import com.mysticalshop.auth_service.service.TokenService;
import com.mysticalshop.auth_service.util.TokenUtil;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

  private final RefreshTokenRepository refreshTokenRepository;
  private final JwtEncoder jwtEncoder;
  private final Clock clock;
  private final JwtProperties jwtProperties;

  @Override
  @Transactional
  public TokenResponse saveRefreshTokenByUser(UserAccount user) {
    return generateAndSaveTokens(user);
  }

  @Override
  @Transactional
  public TokenResponse refreshTokens(String rawRefreshToken) {
    Instant now = clock.instant();
    RefreshToken oldToken =
        refreshTokenRepository
            .findByTokenHashForUpdate(TokenUtil.hashToken(rawRefreshToken))
            .filter(token -> token.getRevokedAt() == null && token.getExpiresAt().isAfter(now))
            .orElseThrow(
                () ->
                    new TokenException(
                        HttpStatus.UNAUTHORIZED,
                        "INVALID_REFRESH_TOKEN",
                        "Refresh token недействителен или срок его действия истёк"));
    oldToken.revoke(now);
    var user = oldToken.getUser();
    return generateAndSaveTokens(user);
  }

  @Override
  @Transactional
  public void revokeRefreshToken(String rawRefreshToken) {
    refreshTokenRepository
        .findByTokenHash(TokenUtil.hashToken(rawRefreshToken))
        .filter(token -> token.getRevokedAt() == null)
        .ifPresent(token -> token.revoke(clock.instant()));
  }

  @Override
  @Transactional
  public void revokeAllRefreshTokensForUser(Long userId) {
    refreshTokenRepository.revokeAllForUser(userId, clock.instant());
  }

  private TokenResponse generateAndSaveTokens(UserAccount user) {
    Instant now = clock.instant();
    String accessToken = buildAccessToken(user.getId(), user.getEmail(), user.getRole().getName(), now);
      String rawRefreshToken = TokenUtil.generateRefreshToken();
      var refreshToken = buildRefreshToken(rawRefreshToken, user, now);
      refreshTokenRepository.save(refreshToken);
    return new TokenResponse(user.getId(), accessToken, rawRefreshToken, now.plus(jwtProperties.getAccessTokenTtl()), refreshToken.getExpiresAt());
  }

  private RefreshToken buildRefreshToken(String rawRefreshToken, UserAccount user, Instant now) {
      return RefreshToken.builder()
        .user(user)
        .tokenHash(TokenUtil.hashToken(rawRefreshToken))
        .expiresAt(now.plus(jwtProperties.getRefreshTokenTtl()))
        .createdAt(now)
        .build();
  }

  private String buildAccessToken(Long userId, String email, String role, Instant now) {
    var claims = buildClaims(userId, email, role, now);
    return jwtEncoder
        .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
  }

  private JwtClaimsSet buildClaims(Long userId, String email, String role, Instant now) {
    return JwtClaimsSet.builder()
        .issuer(jwtProperties.getIssuer())
        .subject(userId.toString())
        .issuedAt(now)
        .expiresAt(now.plus(jwtProperties.getAccessTokenTtl()))
        .claim("email", email)
        .claim("role", role)
        .build();
  }
}
