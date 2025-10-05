package cloud.retail.platform.product.dto;

import cloud.retail.platform.product.domain.ProductStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for product data.
 * Contains all product fields including ID and audit information.
 * Used for all read operations and as response from create/update operations.
 */
public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currency,
        ProductStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
