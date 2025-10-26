package cloud.retail.platform.product.web;

import cloud.retail.platform.product.dto.CreateProductRequest;
import cloud.retail.platform.product.dto.ProductResponse;
import cloud.retail.platform.product.dto.UpdateProductRequest;
import cloud.retail.platform.product.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;
import java.util.List;

/**
 * Step 11: REST Controller exposing CRUD + search endpoints for Product.
 * Follows contract defined in phase1.md Section 6.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        log.debug("createProduct request sku={} name={}", request.sku(), request.name());
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        log.info("product created id={} sku={}", created.id(), created.sku());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/id/{id}")
    public ProductResponse getProductById(@PathVariable UUID id) {
        log.debug("getProductById id={}", id);
        return productService.getById(id);
    }

    @GetMapping("/sku/{sku}")
    public ProductResponse getProductBySku(@PathVariable String sku) {
        log.debug("getProductBySku sku={}", sku);
        return productService.getBySku(sku);
    }

    @GetMapping
    public Page<ProductResponse> searchProducts(@RequestParam(name = "q", required = false) String query,
                                                @PageableDefault(page = 0, size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Pageable effective = clamp(pageable);
        log.debug("searchProducts q='{}' page={} size={} sort={}", query, effective.getPageNumber(), effective.getPageSize(), effective.getSort());
        return productService.search(query, effective);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable UUID id,
                                                          @Valid @RequestBody UpdateProductRequest request) {
        log.debug("updateProduct id={} sku={}", id, request.sku());
        ProductResponse updated = productService.update(id, request);
        log.info("product updated id={} sku={}", updated.id(), updated.sku());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable UUID id) {
        log.debug("deleteProduct id={}", id);
        productService.delete(id);
        log.info("product deleted id={}", id);
    }

    @GetMapping("/all")
    public List<ProductResponse> getAllProducts() {
        log.debug("getAllProducts");
        return productService.getAll();
    }

    // Clamp requested page size to MAX_PAGE_SIZE to prevent excessive responses.
    private Pageable clamp(Pageable pageable) {
        if (pageable.getPageSize() > MAX_PAGE_SIZE) {
            return PageRequest.of(pageable.getPageNumber(), MAX_PAGE_SIZE, pageable.getSort());
        }
        return pageable;
    }
}
