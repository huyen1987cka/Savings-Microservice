package com.bank.transaction.controller;

import com.bank.transaction.dto.response.TokenResponse;
import com.bank.transaction.service.KeycloakAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final KeycloakAuthService keycloakAuthService;

  @PostMapping("/token")
  public TokenResponse token() {
    return keycloakAuthService.fetchToken();
  }
}
