package cloud.retail.platform.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application entry point placed at the simplified root package
 * "cloud.retail.platform.product" so component scanning naturally covers all
 * subpackages (config, domain, repository, service, dto, web, exception, util).
 *
 * Step 1 (Package Structure): Created new base package and moved the application
 * bootstrap class here. Future classes will reside under this base.
 */
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}

