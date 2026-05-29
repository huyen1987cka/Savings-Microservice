package com.bank.transaction.service;

import com.bank.transaction.dto.response.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
public class KeycloakAuthService {

  private final RestClient.Builder restClientBuilder;

  @Value("${keycloak.token-uri}")
  private String tokenUri;

  @Value("${keycloak.client-id}")
  private String clientId;

  @Value("${keycloak.client-secret}")
  private String clientSecret;

  @Value("${keycloak.username}")
  private String username;

  @Value("${keycloak.password}")
  private String password;

  public TokenResponse fetchToken() {
    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    form.add("grant_type", "password");
    form.add("client_id", clientId);
    form.add("client_secret", clientSecret);
    form.add("username", username);
    form.add("password", password);

    try {
      TokenResponse response =
          restClientBuilder
              .build()
              .post()
              .uri(tokenUri)
              .contentType(MediaType.APPLICATION_FORM_URLENCODED)
              .body(form)
              .retrieve()
              .body(TokenResponse.class);

      if (response == null || response.getAccessToken() == null) {
        throw new IllegalStateException("Keycloak returned empty token");
      }
      return response;
    } catch (RestClientException ex) {
      throw new IllegalStateException(
          "Cannot connect to Keycloak at " + tokenUri + ". Ensure Keycloak is running.", ex);
    }
  }
}
