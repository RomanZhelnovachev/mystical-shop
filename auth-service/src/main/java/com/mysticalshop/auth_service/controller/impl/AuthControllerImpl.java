package com.mysticalshop.auth_service.controller.impl;

import com.mysticalshop.auth_service.controller.AuthController;
import com.mysticalshop.auth_service.dto.request.ChangePasswordRequest;
import com.mysticalshop.auth_service.dto.request.CredentialsRequest;
import com.mysticalshop.auth_service.dto.request.RefreshRequest;
import com.mysticalshop.auth_service.dto.response.AuthResponse;
import com.mysticalshop.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthControllerImpl implements AuthController {

  private final AuthService authService;

  @Override
  public AuthResponse register(CredentialsRequest request) {
    return authService.register(request.email(), request.password());
  }

  @Override
  public AuthResponse login(CredentialsRequest request) {
    return authService.login(request.email(), request.password());
  }

  @Override
  public AuthResponse refresh(RefreshRequest request) {
    return authService.refresh(request.refreshToken());
  }

  @Override
  public void logout(RefreshRequest request) {
    authService.logout(request.refreshToken());
  }

  @Override
  public void changePassword(Jwt jwt, ChangePasswordRequest request) {
    authService.changePassword(
        Long.parseLong(jwt.getSubject()), request.currentPassword(), request.newPassword());
  }
}
