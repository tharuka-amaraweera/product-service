package cloud.retail.platform.product.repository;

import cloud.retail.platform.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Step 6 (Repository Layer): Spring Data JPA repository for Product entity.
 * Provides CRUD operations and custom query methods for product data access.
 *
 * Spring Data will auto-generate implementations based on method naming conventions.
 * No manual implementation required for these derived queries.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Find product by SKU (Stock Keeping Unit).
     * Used for direct product lookup and SKU uniqueness validation.
     *
     * @param sku the product SKU to search for
     * @return Optional containing the product if found, empty otherwise
     */
    Optional<Product> findBySku(String sku);

    /**
     * Check if a product exists with the given SKU.
     * Used by service layer to enforce SKU uniqueness before creation/updates.
     *
     * @param sku the SKU to check
     * @return true if product with SKU exists, false otherwise
     */
    boolean existsBySku(String sku);

    /**
     * Search products by name or SKU containing the query string (case-insensitive).
     * Supports the search functionality where users can find products by partial matches
     * in either the product name or SKU field.
     *
     * @param name query string to search in product names
     * @param sku query string to search in product SKUs
     * @param pageable pagination parameters (page, size, sort)
     * @return Page of products matching the search criteria
     */
    Page<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
            String name, String sku, Pageable pageable);
}
