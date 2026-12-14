package com.mysticalshop.auth_service.service.impl;

import com.mysticalshop.auth_service.dto.response.AuthResponse;
import com.mysticalshop.auth_service.exception.AuthException;
import com.mysticalshop.auth_service.model.UserAccount;
import com.mysticalshop.auth_service.model.reference.Role;
import com.mysticalshop.auth_service.repository.UserAccountRepository;
import com.mysticalshop.auth_service.service.AuthService;
import com.mysticalshop.auth_service.service.TokenService;
import com.mysticalshop.auth_service.util.TokenUtil;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserAccountRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public AuthResponse register(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        validate(password, normalizedEmail);
        UserAccount user = userRepository.save(createUser(normalizedEmail, password));
        var tokenInfo = tokenService.saveRefreshTokenByUser(user);
        log.info("Пользователь с Email {} успешно зарегистрирован", email);
        return new AuthResponse(user.getId(), user.getEmail(), tokenInfo.accessToken(), tokenInfo.refreshToken(), tokenInfo.accessExpiresAt());
    }

    @Override
    @Transactional
    public AuthResponse login(String email, String password) {
        UserAccount user = getUserByEmail(email);
        validatePasswordSize(password);
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw invalidCredentials();
        }
        var tokenInfo = tokenService.saveRefreshTokenByUser(user);
        log.info("Пользователь с Email {} вошёл в систему", email);
        return new AuthResponse(user.getId(), user.getEmail(), tokenInfo.accessToken(), tokenInfo.refreshToken(), tokenInfo.accessExpiresAt());
    }

    @Override
    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        var tokenInfo = tokenService.refreshTokens(rawRefreshToken);
    var user = getUserById(tokenInfo.userId());
        log.info("Пользователь с ID {} обновил токены", user.getId());
        return new AuthResponse(user.getId(), user.getEmail(), tokenInfo.accessToken(), tokenInfo.refreshToken(), tokenInfo.accessExpiresAt());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        tokenService.revokeRefreshToken(rawRefreshToken);
        log.info("Refresh токен с хэшем {} успешно отозван", TokenUtil.hashToken(rawRefreshToken));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        validatePasswordSize(newPassword);
        UserAccount user = getUserById(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "CURRENT_PASSWORD_INVALID", "Текущий пароль неверен");
        }
        user.changePasswordHash(passwordEncoder.encode(newPassword));
        tokenService.revokeAllRefreshTokensForUser(userId);
        log.info("Пользователь с ID {} успешно изменил пароль", userId);
    }

    private UserAccount createUser(String email, String password) {
        return UserAccount.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(Role.USER)
                .build();
    }

    private UserAccount getUserByEmail(String email){
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(this::invalidCredentials);
    }

    private UserAccount getUserById(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Аутентификация недействительна: пользователь не найден по ID"));
    }

    private void validate(String password, String email){
        validatePasswordSize(password);
        if (userRepository.existsByEmail(email)) {
            throw new AuthException(HttpStatus.CONFLICT, "EMAIL_ALREADY_REGISTERED", "Аккаунт с таким email уже существует");
        }
    }

    private void validatePasswordSize(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "PASSWORD_TOO_LONG", "Пароль не должен превышать 72 байта в кодировке UTF-8");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private AuthException invalidCredentials() {
        return new AuthException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Неправильный email или пароль");
    }
}
