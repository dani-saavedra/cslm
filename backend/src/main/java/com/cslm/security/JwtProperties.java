package com.cslm.security;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@ConfigurationProperties(prefix = "cslm.jwt")
public class JwtProperties {

    private static final Logger log = LoggerFactory.getLogger(JwtProperties.class);

    // The literal fallback this project shipped with before the H-01 remediation
    // (CWE-321). Kept only so we can detect and refuse it if someone copies it
    // back into JWT_SECRET from old docs/history instead of setting a real value.
    private static final String PUBLISHED_DEFAULT_SECRET =
            "change-this-super-secret-key-for-cslm-please-override-in-prod-0123456789";

    // HS256 wants a key >= 256 bits; require that many bytes regardless of the
    // encoding the operator chose for the raw secret.
    private static final int MIN_SECRET_BYTES = 32;

    private String secret;
    private long expirationMinutes = 30;

    // Runs once at startup instead of lazily on first login, so a misconfigured
    // or missing secret fails the deployment immediately rather than after it
    // looks like it booted fine.
    @PostConstruct
    public void validateOrGenerateSecret() {
        if (secret == null || secret.isBlank()) {
            byte[] randomBytes = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(randomBytes);
            secret = Base64.getEncoder().encodeToString(randomBytes);
            log.warn("JWT_SECRET no fue configurado: se genero una clave aleatoria efimera para esta instancia. "
                    + "Las sesiones emitidas no sobreviviran un reinicio del backend ni funcionaran si se corre "
                    + "mas de una instancia a la vez. Configure JWT_SECRET explicitamente antes de produccion "
                    + "o de un despliegue con varias replicas.");
            return;
        }
        if (PUBLISHED_DEFAULT_SECRET.equals(secret)) {
            throw new IllegalStateException(
                    "cslm.jwt.secret esta usando el valor de ejemplo que antes estaba publicado en el repositorio "
                            + "(CWE-321). Configure JWT_SECRET con un valor propio, no publicado, antes de iniciar "
                            + "la aplicacion.");
        }
        if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "cslm.jwt.secret es demasiado corto: se requieren al menos " + MIN_SECRET_BYTES
                            + " bytes para firmar con HMAC-SHA256.");
        }
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }

    public void setExpirationMinutes(long expirationMinutes) {
        this.expirationMinutes = expirationMinutes;
    }
}
