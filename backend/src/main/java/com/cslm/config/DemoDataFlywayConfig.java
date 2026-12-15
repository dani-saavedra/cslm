package com.cslm.config;

import lombok.RequiredArgsConstructor;
import org.flywaydb.core.api.Location;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * H-02 remediation: V2__seed_data.sql (demo users, applications, certificates and secrets)
 * lives under db/seed rather than db/migration, and this location is only added to Flyway's
 * scan when cslm.demo-data.enabled=true. A deployment that turns demo data off starts with
 * only the schema from db/migration - no demo accounts, no published default passwords.
 */
@Configuration
@RequiredArgsConstructor
public class DemoDataFlywayConfig {

    private static final String SEED_LOCATION = "classpath:db/seed";

    private final DemoDataProperties demoDataProperties;

    @Bean
    public FlywayConfigurationCustomizer demoDataLocationCustomizer() {
        return this::addSeedLocationIfEnabled;
    }

    private void addSeedLocationIfEnabled(FluentConfiguration configuration) {
        if (!demoDataProperties.isEnabled()) {
            return;
        }
        List<Location> locations = new ArrayList<>(Arrays.asList(configuration.getLocations()));
        locations.add(new Location(SEED_LOCATION));
        configuration.locations(locations.toArray(new Location[0]));
    }
}
