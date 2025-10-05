package cloud.retail.platform.product;

import cloud.retail.platform.product.domain.ProductStatus;
import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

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

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    /**
     * Temporary CommandLineRunner for quick smoke testing of service layer.
     * Creates a sample product if none exists with the test SKU.
     * Will be removed once REST endpoints and proper tests are in place.
     */
    @Bean
    CommandLineRunner testServiceLayer(ProductService productService) {
        return args -> {
            try {
                String testSku = "TEST-SKU-001";

                // Check if test product already exists
                try {
                    ProductResponse existing = productService.getBySku(testSku);
                    logger.info("Test product already exists: {} - {}", existing.sku(), existing.name());
                    logger.info("Total products in repository: {}",
                            productService.search(null, org.springframework.data.domain.Pageable.unpaged()).getTotalElements());
                    return;
                } catch (Exception e) {
                    // Product doesn't exist, create it
                    logger.info("Test product not found, creating sample product...");
                }

                // Create a sample product for testing
                CreateProductRequest request = new CreateProductRequest(
                        testSku,
                        "Test Product",
                        "A sample product created during application startup for testing",
                        new BigDecimal("99.99"),
                        "USD",
                        ProductStatus.ACTIVE
                );

                ProductResponse created = productService.create(request);
                logger.info("Successfully created test product: ID={}, SKU={}, Name={}",
                        created.id(), created.sku(), created.name());

                // Test retrieval by ID
                ProductResponse retrieved = productService.getById(created.id());
                logger.info("Successfully retrieved product by ID: {}", retrieved.name());

                logger.info("Service layer smoke test completed successfully!");

            } catch (Exception e) {
                logger.error("Service layer smoke test failed", e);
            }
        };
    }
}
