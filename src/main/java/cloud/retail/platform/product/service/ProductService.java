package cloud.retail.platform.product.service;

import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.dto.UpdateProductRequest;
import cloud.retail.platform.product.exception.DuplicateSkuException;
import cloud.retail.platform.product.exception.ProductNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import java.util.List;

/**
 * Service interface for Product operations.
 * Defines the business contract for product management including CRUD operations,
 * search functionality, and business rule enforcement (e.g., SKU uniqueness).
 */
public interface ProductService {

    /**
     * Creates a new product with unique SKU validation.
     *
     * @param request the product creation request
     * @return created product response with generated ID and audit fields
     * @throws DuplicateSkuException if SKU already exists
     */
    ProductResponse create(CreateProductRequest request);

    /**
     * Retrieves a product by its unique identifier.
     *
     * @param id the product UUID
     * @return product response
     * @throws ProductNotFoundException if product not found
     */
    ProductResponse getById(UUID id);

    /**
     * Retrieves a product by its SKU.
     *
     * @param sku the product SKU
     * @return product response
     * @throws ProductNotFoundException if product not found
     */
    ProductResponse getBySku(String sku);

    /**
     * Searches products with optional query filter and pagination.
     * Query searches both SKU and name fields (case-insensitive contains).
     *
     * @param query optional search query (null/empty returns all)
     * @param pageable pagination and sorting parameters
     * @return paginated product results
     */
    Page<ProductResponse> search(String query, Pageable pageable);

    /**
     * Updates an existing product with SKU uniqueness validation.
     *
     * @param id the product UUID to update
     * @param request the update request
     * @return updated product response
     * @throws ProductNotFoundException if product not found
     * @throws DuplicateSkuException if new SKU conflicts with another product
     */
    ProductResponse update(UUID id, UpdateProductRequest request);

    /**
     * Deletes a product by ID (hard delete in Phase 1).
     *
     * @param id the product UUID to delete
     * @throws ProductNotFoundException if product not found
     */
    void delete(UUID id);

    /**
     * Retrieves all products without pagination.
     * Intended for administrative or small datasets; prefer paginated search for large datasets.
     *
     * @return list of all products
     */
    List<ProductResponse> getAll();
}
