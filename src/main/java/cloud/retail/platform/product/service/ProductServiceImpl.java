package cloud.retail.platform.product.service;

import cloud.retail.platform.product.domain.Product;
import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.dto.UpdateProductRequest;
import cloud.retail.platform.product.exception.DuplicateSkuException;
import cloud.retail.platform.product.exception.ProductNotFoundException;
import cloud.retail.platform.product.mapper.ProductMapper; // Step 8: new mapper import
import cloud.retail.platform.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * Implementation of ProductService providing business logic for product operations.
 * Handles SKU uniqueness validation, transaction management, and delegates mapping to ProductMapper (Step 8).
 */
@Service
@Transactional(readOnly = true) // Default to read-only, override for write operations
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper; // Step 8: injected mapper

    // Step 8: constructor updated to include ProductMapper
    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public ProductResponse create(CreateProductRequest request) {
        // Validate SKU uniqueness
        if (productRepository.existsBySku(request.sku())) {
            throw DuplicateSkuException.forCreate(request.sku());
        }

        // Step 8: Use mapper to create new entity from request
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct); // Step 8: delegate mapping
    }

    @Override
    public ProductResponse getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));
        return productMapper.toResponse(product); // Step 8: delegate mapping
    }

    @Override
    public ProductResponse getBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> ProductNotFoundException.bySku(sku));
        return productMapper.toResponse(product); // Step 8: delegate mapping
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

        // Step 8: map each entity via mapper
        return products.map(productMapper::toResponse);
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

        // Step 8: apply update via mapper (mutates managed entity)
        productMapper.applyUpdate(existingProduct, request);
        Product savedProduct = productRepository.save(existingProduct);
        return productMapper.toResponse(savedProduct); // Step 8: delegate mapping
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

    // Step 8: Removed private mapToResponse method; mapping now centralized in ProductMapper
}
