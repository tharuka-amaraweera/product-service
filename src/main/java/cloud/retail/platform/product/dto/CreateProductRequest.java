package cloud.retail.platform.product.dto;

import cloud.retail.platform.product.domain.ProductStatus;

import java.math.BigDecimal;

/**
 * Request DTO for creating a new product.
 * Contains all required fields for product creation (ID and audit fields are generated).
 */
public record CreateProductRequest(
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currency,
        ProductStatus status
) {
}
