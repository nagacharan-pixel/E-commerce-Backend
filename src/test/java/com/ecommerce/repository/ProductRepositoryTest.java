package com.ecommerce.repository;

import com.ecommerce.model.entity.Category;
import com.ecommerce.model.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for ProductRepository.
 * Uses @DataJpaTest which auto-configures H2, JPA, and rolls back after each test.
 */
@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        // Clear managed entities to avoid conflicts with Flyway seed data
        entityManager.clear();

        // Create a test category
        testCategory = new Category();
        testCategory.setName("Test Category " + System.nanoTime());
        testCategory.setDescription("Test category for product tests");
        testCategory = entityManager.persistAndFlush(testCategory);
    }

    @Test
    @DisplayName("Should save and find product by ID")
    void shouldSaveAndFindProduct() {
        // Given
        Product product = Product.builder()
                .name("Test Product")
                .description("A test product")
                .price(new BigDecimal("29.99"))
                .stock(100)
                .sku("TEST-SKU-" + System.nanoTime())
                .category(testCategory)
                .isActive(true)
                .build();

        Product saved = entityManager.persistAndFlush(product);

        // When
        Optional<Product> found = productRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Product");
        assertThat(found.get().getPrice()).isEqualByComparingTo(new BigDecimal("29.99"));
        assertThat(found.get().getStock()).isEqualTo(100);
    }

    @Test
    @DisplayName("Should find product by SKU")
    void shouldFindBySku() {
        // Given
        String sku = "UNIQUE-SKU-" + System.nanoTime();
        Product product = Product.builder()
                .name("SKU Test Product")
                .price(new BigDecimal("49.99"))
                .stock(50)
                .sku(sku)
                .category(testCategory)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(product);

        // When
        Optional<Product> found = productRepository.findBySku(sku);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getSku()).isEqualTo(sku);
    }

    @Test
    @DisplayName("Should search products by name keyword")
    void shouldSearchByName() {
        // Given
        String uniqueName = "Xylophone-" + System.nanoTime();
        Product product = Product.builder()
                .name(uniqueName)
                .price(new BigDecimal("199.99"))
                .stock(10)
                .category(testCategory)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(product);

        // When
        Page<Product> results = productRepository.searchByName("Xylophone", PageRequest.of(0, 10));

        // Then
        assertThat(results.getContent()).isNotEmpty();
        assertThat(results.getContent().get(0).getName()).contains("Xylophone");
    }

    @Test
    @DisplayName("Should find products by price range")
    void shouldFindByPriceRange() {
        // Given
        Product cheap = Product.builder()
                .name("Cheap Product " + System.nanoTime())
                .price(new BigDecimal("5.00"))
                .stock(100)
                .category(testCategory)
                .isActive(true)
                .build();
        Product expensive = Product.builder()
                .name("Expensive Product " + System.nanoTime())
                .price(new BigDecimal("500.00"))
                .stock(10)
                .category(testCategory)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(cheap);
        entityManager.persistAndFlush(expensive);

        // When
        Page<Product> results = productRepository.findByPriceRange(
                new BigDecimal("1.00"), new BigDecimal("10.00"), PageRequest.of(0, 100));

        // Then
        assertThat(results.getContent()).allMatch(p ->
                p.getPrice().compareTo(new BigDecimal("1.00")) >= 0 &&
                p.getPrice().compareTo(new BigDecimal("10.00")) <= 0);
    }

    @Test
    @DisplayName("Should check SKU existence")
    void shouldCheckSkuExists() {
        // Given
        String sku = "EXISTS-SKU-" + System.nanoTime();
        Product product = Product.builder()
                .name("Existence Test " + System.nanoTime())
                .price(new BigDecimal("9.99"))
                .stock(1)
                .sku(sku)
                .category(testCategory)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(product);

        // When & Then
        assertThat(productRepository.existsBySku(sku)).isTrue();
        assertThat(productRepository.existsBySku("NON-EXISTENT-SKU")).isFalse();
    }

    @Test
    @DisplayName("Should find products by category")
    void shouldFindByCategory() {
        // Given
        Product product = Product.builder()
                .name("Category Test " + System.nanoTime())
                .price(new BigDecimal("15.00"))
                .stock(25)
                .category(testCategory)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(product);

        // When
        Page<Product> results = productRepository.findByCategoryId(
                testCategory.getId(), PageRequest.of(0, 10));

        // Then
        assertThat(results.getContent()).isNotEmpty();
        assertThat(results.getContent()).allMatch(p ->
                p.getCategory().getId().equals(testCategory.getId()));
    }
}
