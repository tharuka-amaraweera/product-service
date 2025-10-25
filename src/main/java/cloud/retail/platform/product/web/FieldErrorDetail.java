package cloud.retail.platform.product.web;

/**
 * Step 10: Represents a single field validation error.
 * Used within ErrorResponse to communicate validation failures to clients.
 */
public record FieldErrorDetail(
        String field,
        String message
) {
}

