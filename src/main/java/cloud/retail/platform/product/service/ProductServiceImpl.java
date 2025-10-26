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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ProductService providing business logic for product operations.
 * Handles SKU uniqueness validation, transaction management, and delegates mapping to ProductMapper (Step 8).
 */
@Service
@Transactional(readOnly = true) // Default to read-only, override for write operations
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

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
        log.debug("service:create sku={}", request.sku());
        // Validate SKU uniqueness
        if (productRepository.existsBySku(request.sku())) {
            log.debug("service:create duplicate sku detected sku={}", request.sku());
            throw DuplicateSkuException.forCreate(request.sku());
        }

        // Step 8: Use mapper to create new entity from request
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        log.debug("service:create persisted id={} sku={}", savedProduct.getId(), savedProduct.getSku());
        return productMapper.toResponse(savedProduct); // Step 8: delegate mapping
    }

    @Override
    public ProductResponse getById(UUID id) {
        log.debug("service:getById id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));
        return productMapper.toResponse(product); // Step 8: delegate mapping
    }

    @Override
    public ProductResponse getBySku(String sku) {
        log.debug("service:getBySku sku={}", sku);
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> ProductNotFoundException.bySku(sku));
        return productMapper.toResponse(product); // Step 8: delegate mapping
    }

    @Override
    public Page<ProductResponse> search(String query, Pageable pageable) {
        log.debug("service:search q='{}' page={} size={} sort={}", query, pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        Page<Product> products;

        if (StringUtils.hasText(query)) {
            // Search by SKU or name (case-insensitive contains)
            products = productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
                    query, query, pageable);
        } else {
            // Return all products with pagination
            products = productRepository.findAll(pageable);
        }

        log.debug("service:search results pageElements={} totalElements={}", products.getNumberOfElements(), products.getTotalElements());
        // Step 8: map each entity via mapper
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public ProductResponse update(UUID id, UpdateProductRequest request) {
        log.debug("service:update id={} sku={}", id, request.sku());
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));

        // Validate SKU uniqueness if SKU is being changed
        if (!existingProduct.getSku().equals(request.sku()) &&
            productRepository.existsBySku(request.sku())) {
            log.debug("service:update duplicate sku detected newSku={} id={}", request.sku(), id);
            throw DuplicateSkuException.forUpdate(request.sku(), id);
        }

        // Step 8: apply update via mapper (mutates managed entity)
        productMapper.applyUpdate(existingProduct, request);
        Product savedProduct = productRepository.save(existingProduct);
        log.debug("service:update persisted id={} sku={}", savedProduct.getId(), savedProduct.getSku());
        return productMapper.toResponse(savedProduct); // Step 8: delegate mapping
    }

    @Override
    @Transactional // Write operation - needs full transaction
    public void delete(UUID id) {
        log.debug("service:delete id={}", id);
        if (!productRepository.existsById(id)) {
            throw ProductNotFoundException.byId(id);
        }
        // Hard delete in Phase 1 (could be soft delete in future phases)
        productRepository.deleteById(id);
        log.debug("service:delete completed id={}", id);
    }

    @Override
    public List<ProductResponse> getAll() {
        log.debug("service:getAll");
        List<Product> products = productRepository.findAll();
        return products.stream().map(productMapper::toResponse).collect(Collectors.toList());
    }

    // Step 8: Removed private mapToResponse method; mapping now centralized in ProductMapper
}
