package cloud.retail.platform.product.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Local-only Flyway behavior: if validation fails due to checksum mismatch,
 * automatically repair and re-run migrations. This avoids manual DB cleanup
 * during iterative development where V1 may change.
 */
@Configuration
@Profile("local")
public class FlywayLocalConfig {

    @Bean
    public FlywayMigrationStrategy repairOnValidationError() {
        return new FlywayMigrationStrategy() {
            @Override
            public void migrate(Flyway flyway) {
                try {
                    flyway.migrate();
                } catch (FlywayValidateException ex) {
                    // In local dev, fix checksum drift and try again
                    flyway.repair();
                    flyway.migrate();
                }
            }
        };
    }
}

