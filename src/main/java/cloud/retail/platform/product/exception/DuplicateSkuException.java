package cloud.retail.platform.product.exception;

/**
 * Exception thrown when attempting to create or update a product with a SKU that already exists.
 * This enforces the business rule that SKUs must be unique across all products.
 * Should result in HTTP 409 Conflict responses.
 */
public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String message) {
        super(message);
    }

    public DuplicateSkuException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates exception for duplicate SKU during creation.
     */
    public static DuplicateSkuException forCreate(String sku) {
        return new DuplicateSkuException("Product with SKU '" + sku + "' already exists");
    }

    /**
     * Creates exception for duplicate SKU during update.
     */
    public static DuplicateSkuException forUpdate(String sku, java.util.UUID currentId) {
        return new DuplicateSkuException("Product with SKU '" + sku + "' already exists (current product id: " + currentId + ")");
    }
}
