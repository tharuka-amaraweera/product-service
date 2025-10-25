package cloud.retail.platform.product.mapper;

import cloud.retail.platform.product.domain.Product;
import cloud.retail.platform.product.domain.ProductStatus;
import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.dto.UpdateProductRequest;
import org.springframework.stereotype.Component;

/**
 * Step 8: Dedicated mapper extracted from ProductServiceImpl
 * Responsible ONLY for translating between domain entity (Product) and DTOs.
 * Keeping this logic isolated improves testability, readability, and prepares
 * us for a potential future switch to MapStruct (if/when desired) without
 * touching service/business logic.
 */
@Component
public class ProductMapper {

    /**
     * Creates a new Product entity from an incoming creation request.
     * ID, audit fields, and version are handled by JPA lifecycle and @Version.
     */
    public Product toEntity(CreateProductRequest request) {
        // Minimal defensive programming; request validation handled at controller layer later.
        Product p = new Product();
        p.setSku(request.sku());
        p.setName(request.name());
        p.setDescription(request.description());
        p.setPrice(request.price());
        p.setCurrency(request.currency());
        // Step 9: defensive default if status unexpectedly null after validation layer
        p.setStatus(request.status() != null ? request.status() : ProductStatus.ACTIVE);
        return p;
    }

    /**
     * Applies an update request onto an existing managed Product entity.
     * Using mutation keeps Hibernate dirty tracking efficient.
     */
    public void applyUpdate(Product target, UpdateProductRequest request) {
        target.setSku(request.sku());
        target.setName(request.name());
        target.setDescription(request.description());
        target.setPrice(request.price());
        target.setCurrency(request.currency());
        // Step 9: defensive default
        target.setStatus(request.status() != null ? request.status() : ProductStatus.ACTIVE);
    }

    /**
     * Converts a Product entity to an outward-facing DTO.
     */
    public ProductResponse toResponse(Product product) {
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
