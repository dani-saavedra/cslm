package com.cslm.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.Location;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Covers the H-02 remediation: the demo seed migration only gets scanned when demo data is on.
class DemoDataFlywayConfigTest {

    private FluentConfiguration freshConfiguration() {
        return Flyway.configure().locations("classpath:db/migration");
    }

    @Test
    void addsTheSeedLocationWhenDemoDataIsEnabled() {
        DemoDataProperties properties = new DemoDataProperties();
        properties.setEnabled(true);
        DemoDataFlywayConfig config = new DemoDataFlywayConfig(properties);
        FluentConfiguration configuration = freshConfiguration();

        config.demoDataLocationCustomizer().customize(configuration);

        List<String> locations = List.of(configuration.getLocations()).stream().map(Location::toString).toList();
        assertThat(locations).contains("classpath:db/migration", "classpath:db/seed");
    }

    @Test
    void leavesLocationsUnchangedWhenDemoDataIsDisabled() {
        DemoDataProperties properties = new DemoDataProperties();
        properties.setEnabled(false);
        DemoDataFlywayConfig config = new DemoDataFlywayConfig(properties);
        FluentConfiguration configuration = freshConfiguration();

        config.demoDataLocationCustomizer().customize(configuration);

        List<String> locations = List.of(configuration.getLocations()).stream().map(Location::toString).toList();
        assertThat(locations).containsExactly("classpath:db/migration");
    }
}
