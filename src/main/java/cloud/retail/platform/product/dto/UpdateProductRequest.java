package cloud.retail.platform.product.dto;

import cloud.retail.platform.product.domain.ProductStatus;

import java.math.BigDecimal;

/**
 * Request DTO for updating an existing product.
 * Contains all mutable fields that can be updated (excludes ID, SKU, and audit fields).
 * SKU is included but handled specially - it can be updated with uniqueness validation.
 */
public record UpdateProductRequest(
        String sku,
        String name,
        String description,
        BigDecimal price,
        String currency,
        ProductStatus status
) {
}
