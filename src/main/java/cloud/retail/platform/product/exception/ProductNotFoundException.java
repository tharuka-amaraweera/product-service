package cloud.retail.platform.product.exception;

/**
 * Exception thrown when a requested product cannot be found.
 * This is a business exception that should result in HTTP 404 responses.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }

    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates exception for product not found by ID.
     */
    public static ProductNotFoundException byId(java.util.UUID id) {
        return new ProductNotFoundException("Product not found with id: " + id);
    }

    /**
     * Creates exception for product not found by SKU.
     */
    public static ProductNotFoundException bySku(String sku) {
        return new ProductNotFoundException("Product not found with sku: " + sku);
    }
}
