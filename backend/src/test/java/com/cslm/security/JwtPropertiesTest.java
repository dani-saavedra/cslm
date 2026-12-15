package com.cslm.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Covers the H-01 remediation: no hardcoded JWT secret ships with the app anymore.
class JwtPropertiesTest {

    @Test
    void generatesARandomSecretWhenNoneIsConfigured() {
        JwtProperties properties = new JwtProperties();
        properties.validateOrGenerateSecret();

        assertThat(properties.getSecret()).isNotBlank();
        assertThat(properties.getSecret().getBytes().length).isGreaterThanOrEqualTo(32);

        JwtProperties other = new JwtProperties();
        other.validateOrGenerateSecret();
        assertThat(other.getSecret()).isNotEqualTo(properties.getSecret());
    }

    @Test
    void refusesThePreviouslyPublishedDefaultSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("change-this-super-secret-key-for-cslm-please-override-in-prod-0123456789");

        assertThatThrownBy(properties::validateOrGenerateSecret)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void refusesASecretThatIsTooShort() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("too-short");

        assertThatThrownBy(properties::validateOrGenerateSecret)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void acceptsAProperlySizedCustomSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("a-properly-sized-custom-secret-for-this-test-0123456789");

        properties.validateOrGenerateSecret();

        assertThat(properties.getSecret()).isEqualTo("a-properly-sized-custom-secret-for-this-test-0123456789");
    }
}
