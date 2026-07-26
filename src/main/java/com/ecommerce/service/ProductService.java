package com.ecommerce.service;

import com.ecommerce.config.CacheConfig;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.*;
import com.ecommerce.model.entity.Category;
import com.ecommerce.model.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service for product management with inventory tracking.
 * Uses @Transactional for write operations and @Cacheable for read optimization.
 */
@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Get all active products with pagination.
     */
    @Transactional(readOnly = true)
    public PagedResponse<ProductDTO> getAllProducts(Pageable pageable) {
        log.debug("Fetching all active products, page: {}", pageable.getPageNumber());
        Page<ProductDTO> page = productRepository.findAllActiveWithCategory(pageable)
                .map(this::mapToDTO);
        return PagedResponse.from(page);
    }

    /**
     * Get a single product by ID with category details.
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.PRODUCT_DETAIL_CACHE, key = "#id")
    public ProductDTO getProductById(Long id) {
        log.debug("Fetching product by ID: {}", id);
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return mapToDTO(product);
    }

    /**
     * Get products by category with pagination.
     */
    @Transactional(readOnly = true)
    public PagedResponse<ProductDTO> getProductsByCategory(Long categoryId, Pageable pageable) {
        log.debug("Fetching products for category: {}", categoryId);
        Page<ProductDTO> page = productRepository.findByCategoryId(categoryId, pageable)
                .map(this::mapToDTO);
        return PagedResponse.from(page);
    }

    /**
     * Search products by name keyword.
     */
    @Transactional(readOnly = true)
    public PagedResponse<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        Page<ProductDTO> page = productRepository.searchByName(keyword, pageable)
                .map(this::mapToDTO);
        return PagedResponse.from(page);
    }

    /**
     * Filter products by price range.
     */
    @Transactional(readOnly = true)
    public PagedResponse<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.debug("Fetching products in price range: {} - {}", minPrice, maxPrice);
        Page<ProductDTO> page = productRepository.findByPriceRange(minPrice, maxPrice, pageable)
                .map(this::mapToDTO);
        return PagedResponse.from(page);
    }

    /**
     * Create a new product.
     */
    @Transactional
    @CacheEvict(value = {CacheConfig.PRODUCTS_CACHE, CacheConfig.PRODUCT_DETAIL_CACHE}, allEntries = true)
    public ProductDTO createProduct(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());

        // Check for duplicate SKU
        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "sku", request.getSku());
        }

        // Validate category exists
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .sku(request.getSku())
                .imageUrl(request.getImageUrl())
                .category(category)
                .isActive(true)
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created with ID: {}", saved.getId());
        return mapToDTO(saved);
    }

    /**
     * Update an existing product.
     */
    @Transactional
    @CacheEvict(value = {CacheConfig.PRODUCTS_CACHE, CacheConfig.PRODUCT_DETAIL_CACHE}, allEntries = true)
    public ProductDTO updateProduct(Long id, UpdateProductRequest request) {
        log.info("Updating product ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStock() != null) {
            product.setStock(request.getStock());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            product.setCategory(category);
        }

        Product updated = productRepository.save(product);
        log.info("Product updated: {}", updated.getId());
        return mapToDTO(updated);
    }

    /**
     * Soft delete a product (set isActive to false).
     */
    @Transactional
    @CacheEvict(value = {CacheConfig.PRODUCTS_CACHE, CacheConfig.PRODUCT_DETAIL_CACHE}, allEntries = true)
    public void deleteProduct(Long id) {
        log.info("Soft deleting product ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setIsActive(false);
        productRepository.save(product);
        log.info("Product soft deleted: {}", id);
    }

    /**
     * Update product stock (used internally by OrderService).
     */
    @Transactional
    @CacheEvict(value = CacheConfig.PRODUCT_DETAIL_CACHE, key = "#productId")
    public void updateStock(Long productId, int quantityChange) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (quantityChange < 0) {
            product.decreaseStock(Math.abs(quantityChange));
        } else {
            product.increaseStock(quantityChange);
        }
        productRepository.save(product);
        log.info("Stock updated for product {}: change={}, new stock={}", productId, quantityChange, product.getStock());
    }

    // ---- Mapping Helper ----

    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .sku(product.getSku())
                .imageUrl(product.getImageUrl())
                .isActive(product.getIsActive())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
