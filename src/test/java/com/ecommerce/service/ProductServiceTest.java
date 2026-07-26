package com.ecommerce.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.CreateProductRequest;
import com.ecommerce.model.dto.ProductDTO;
import com.ecommerce.model.entity.Category;
import com.ecommerce.model.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService using Mockito.
 * Tests service logic in isolation from the database.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category testCategory;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Electronics");

        testProduct = Product.builder()
                .name("Test Product")
                .description("A test product")
                .price(new BigDecimal("99.99"))
                .stock(50)
                .sku("TEST-SKU")
                .category(testCategory)
                .isActive(true)
                .build();
        testProduct.setId(1L);
    }

    @Test
    @DisplayName("Should get product by ID")
    void shouldGetProductById() {
        // Given
        when(productRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(testProduct));

        // When
        ProductDTO result = productService.getProductById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Product");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("99.99"));
        assertThat(result.getCategoryName()).isEqualTo("Electronics");
        verify(productRepository, times(1)).findByIdWithCategory(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existent product")
    void shouldThrowForNonExistentProduct() {
        // Given
        when(productRepository.findByIdWithCategory(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product");
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProduct() {
        // Given
        CreateProductRequest request = CreateProductRequest.builder()
                .name("New Product")
                .description("Brand new product")
                .price(new BigDecimal("149.99"))
                .stock(100)
                .sku("NEW-SKU")
                .categoryId(1L)
                .build();

        when(productRepository.existsBySku("NEW-SKU")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        // When
        ProductDTO result = productService.createProduct(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("New Product");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("149.99"));
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should soft delete product")
    void shouldSoftDeleteProduct() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository).save(argThat(product -> !product.getIsActive()));
    }

    @Test
    @DisplayName("Should update stock correctly")
    void shouldUpdateStock() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When - decrease stock by 10
        productService.updateStock(1L, -10);

        // Then
        verify(productRepository).save(argThat(product -> product.getStock() == 40));
    }
}
