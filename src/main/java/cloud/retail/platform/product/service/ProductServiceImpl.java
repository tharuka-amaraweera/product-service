package cloud.retail.platform.product.service;

import cloud.retail.platform.product.domain.Product;
import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.dto.UpdateProductRequest;
import cloud.retail.platform.product.exception.DuplicateSkuException;
import cloud.retail.platform.product.exception.ProductNotFoundException;
import cloud.retail.platform.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * Implementation of ProductService providing business logic for product operations.
 * Handles SKU uniqueness validation, entity-DTO mapping, and transaction management.
 */
@Service
@Transactional(readOnly = true) // Default to read-only, override for write operations
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public ProductResponse create(CreateProductRequest request) {
        // Validate SKU uniqueness
        if (productRepository.existsBySku(request.sku())) {
            throw DuplicateSkuException.forCreate(request.sku());
        }

        // Create and save new product entity
        Product product = new Product();
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCurrency(request.currency());
        product.setStatus(request.status());

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    @Override
    public ProductResponse getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));

        return mapToResponse(product);
    }

    @Override
    public ProductResponse getBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> ProductNotFoundException.bySku(sku));

        return mapToResponse(product);
    }

    @Override
    public Page<ProductResponse> search(String query, Pageable pageable) {
        Page<Product> products;

        if (StringUtils.hasText(query)) {
            // Search by SKU or name (case-insensitive contains)
            products = productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
                    query, query, pageable);
        } else {
            // Return all products with pagination
            products = productRepository.findAll(pageable);
        }

        return products.map(this::mapToResponse);
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public ProductResponse update(UUID id, UpdateProductRequest request) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));

        // Validate SKU uniqueness if SKU is being changed
        if (!existingProduct.getSku().equals(request.sku()) &&
            productRepository.existsBySku(request.sku())) {
            throw DuplicateSkuException.forUpdate(request.sku(), id);
        }

        // Update mutable fields
        existingProduct.setSku(request.sku());
        existingProduct.setName(request.name());
        existingProduct.setDescription(request.description());
        existingProduct.setPrice(request.price());
        existingProduct.setCurrency(request.currency());
        existingProduct.setStatus(request.status());

        Product savedProduct = productRepository.save(existingProduct);

        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw ProductNotFoundException.byId(id);
        }

        // Hard delete in Phase 1 (could be soft delete in future phases)
        productRepository.deleteById(id);
    }

    /**
     * Maps Product entity to ProductResponse DTO.
     * Temporary manual mapping - will be replaced with dedicated mapper in Step 8.
     */
    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
