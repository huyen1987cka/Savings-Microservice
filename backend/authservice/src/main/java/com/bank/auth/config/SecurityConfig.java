package com.bank.auth.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/readiness").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> {})
                        .authenticationEntryPoint(customAuthenticationEntryPoint())
                )
                .addFilterAfter(keycloakUnreachableFilter(), BearerTokenAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint customAuthenticationEntryPoint() {
        return (HttpServletRequest request, HttpServletResponse response,
                org.springframework.security.core.AuthenticationException authException) -> {

            // Check if this is a Keycloak unreachable scenario
            if (isKeycloakUnreachable(authException)) {
                writeErrorResponse(response, request, HttpStatus.SERVICE_UNAVAILABLE,
                        "Authentication provider is unavailable. Please try again later.");
            } else {
                String message = determineAuthErrorMessage(authException);
                writeErrorResponse(response, request, HttpStatus.UNAUTHORIZED, message);
            }
        };
    }

    private OncePerRequestFilter keycloakUnreachableFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            jakarta.servlet.FilterChain filterChain)
                    throws jakarta.servlet.ServletException, IOException {
                try {
                    filterChain.doFilter(request, response);
                } catch (Exception ex) {
                    if (isConnectionException(ex)) {
                        log.error("Keycloak server unreachable: {}", ex.getMessage());
                        writeErrorResponse(response, request, HttpStatus.SERVICE_UNAVAILABLE,
                                "Authentication provider is unavailable. Please try again later.");
                    } else {
                        throw ex;
                    }
                }
            }
        };
    }

    private boolean isKeycloakUnreachable(org.springframework.security.core.AuthenticationException authException) {
        Throwable cause = authException;
        while (cause != null) {
            if (isConnectionRelated(cause)) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private boolean isConnectionException(Throwable ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (isConnectionRelated(cause)) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private boolean isConnectionRelated(Throwable cause) {
        if (cause instanceof java.net.ConnectException
                || cause instanceof java.net.UnknownHostException
                || cause instanceof java.net.SocketTimeoutException) {
            return true;
        }
        String message = cause.getMessage();
        return message != null && (
                message.contains("Connection refused")
                        || message.contains("Unable to resolve the Configuration URI")
                        || message.contains("connect timed out")
                        || message.contains("Network is unreachable")
        );
    }

    private String determineAuthErrorMessage(org.springframework.security.core.AuthenticationException authException) {
        String message = authException.getMessage();
        if (message != null && message.toLowerCase().contains("expired")) {
            return "Token has expired";
        }
        return "Authentication is required to access this resource";
    }

    private void writeErrorResponse(HttpServletResponse response, HttpServletRequest request,
                                    HttpStatus status, String message) throws IOException {
        String timestamp = Instant.now().toString();
        String path = request.getRequestURI();
        String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"fieldErrors\":null}",
                escapeJson(timestamp), status.value(), escapeJson(status.getReasonPhrase()),
                escapeJson(message), escapeJson(path)
        );

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(json);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
