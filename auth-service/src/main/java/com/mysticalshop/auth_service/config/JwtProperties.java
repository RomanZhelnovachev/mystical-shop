package com.mysticalshop.auth_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "security.jwt")
@Data
public class JwtProperties {
    private String issuer;
    private Duration accessTokenTtl;
    private Duration refreshTokenTtl;
    private String secretBase64;
}
