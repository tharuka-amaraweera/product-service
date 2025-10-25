package cloud.retail.platform.product.dto;

import cloud.retail.platform.product.domain.ProductStatus;
import jakarta.validation.constraints.*; // Step 9: Bean Validation imports

import java.math.BigDecimal;

/**
 * Request DTO for updating an existing product.
 * Step 9: Bean Validation annotations added to enforce input constraints.
 */
public record UpdateProductRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 5000) String description,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "must be 3-letter ISO code") String currency,
        @NotNull ProductStatus status
) {
}
