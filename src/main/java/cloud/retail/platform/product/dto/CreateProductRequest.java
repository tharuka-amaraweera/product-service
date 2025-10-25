package cloud.retail.platform.product.dto;

import cloud.retail.platform.product.domain.ProductStatus;
// Step 9: Bean Validation imports
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request DTO for creating a new product.
 * Step 9: Bean Validation annotations added to enforce input constraints.
 */
public record CreateProductRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 5000) String description,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "must be 3-letter ISO code") String currency,
        @NotNull ProductStatus status
) {
}
