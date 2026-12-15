package com.cslm.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record LoginResponse(
            String token,
            String username,
            List<String> roles,
            LocalDateTime expiresAt
    ) {}

    // Tells the frontend whether to offer "Sign in with Google" - driven entirely by
    // cslm.sso.google.enabled, so the UI always matches what the backend will actually do.
    // demoDataEnabled mirrors cslm.demo-data.enabled (H-02): only then does the login page's
    // "Usuarios de prueba" hint make sense to show - those accounts don't exist otherwise.
    public record AuthConfigResponse(boolean googleSsoEnabled, boolean demoDataEnabled) {}
}
