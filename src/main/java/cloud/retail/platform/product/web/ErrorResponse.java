package cloud.retail.platform.product.web;

import java.time.Instant;
import java.util.List;

/**
 * Step 10: Standardized error response structure for all API errors.
 * Aligns with Section 8 (Error Handling & Response Format) of phase1.md.
 *
 * Provides consistent error information including validation field errors,
 * correlation ID (populated in Step 12), and request context.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String correlationId,
        List<FieldErrorDetail> fieldErrors
) {
}

