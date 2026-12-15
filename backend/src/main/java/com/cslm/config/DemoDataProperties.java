package com.cslm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * H-02 remediation: the demo users/applications/certificates seeded for local use (and the
 * "Usuarios de prueba" hint on the login page) are now gated behind this single switch
 * instead of always running. Defaults to true (docker-compose/local dev keep working out of
 * the box); set CSLM_DEMO_DATA_ENABLED=false for any environment that isn't a disposable demo.
 * See DemoDataFlywayConfig for where this actually skips the seed migration.
 */
@ConfigurationProperties(prefix = "cslm.demo-data")
public class DemoDataProperties {
    private boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
