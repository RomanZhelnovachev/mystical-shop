package com.mysticalshop.auth_service.service;

import com.mysticalshop.auth_service.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(String email, String password);

    AuthResponse login(String email, String password);

    AuthResponse refresh(String rawRefreshToken);

    void logout(String rawRefreshToken);

    void changePassword(Long userId, String currentPassword, String newPassword);
}
