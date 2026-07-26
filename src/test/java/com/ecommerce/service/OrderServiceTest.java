package com.ecommerce.service;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.CreateOrderRequest;
import com.ecommerce.model.dto.OrderDTO;
import com.ecommerce.model.dto.OrderItemRequest;
import com.ecommerce.model.entity.Category;
import com.ecommerce.model.entity.Product;
import com.ecommerce.model.entity.User;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.Role;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for OrderService.
 * Tests transactional order creation with stock management.
 * Uses @SpringBootTest for full context and @Transactional for rollback.
 */
@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private OrderRepository orderRepository;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        // Create fresh test data for each test
        testUser = User.builder()
                .username("testuser_" + System.nanoTime())
                .email("test_" + System.nanoTime() + "@test.com")
                .password("password")
                .firstName("Test")
                .lastName("User")
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();
        testUser = userRepository.save(testUser);

        Category category = new Category();
        category.setName("Test Category " + System.nanoTime());
        category.setDescription("Test category");
        category = categoryRepository.save(category);

        testProduct = Product.builder()
                .name("Test Product " + System.nanoTime())
                .description("A test product")
                .price(new BigDecimal("99.99"))
                .stock(100)
                .sku("TST-" + System.nanoTime())
                .category(category)
                .isActive(true)
                .build();
        testProduct = productRepository.save(testProduct);
    }

    @Test
    @DisplayName("Should create order and decrement stock")
    void shouldCreateOrderAndDecrementStock() {
        // Given
        int initialStock = testProduct.getStock();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .userId(testUser.getId())
                .shippingAddress("123 Test Ave")
                .items(List.of(
                        OrderItemRequest.builder()
                                .productId(testProduct.getId())
                                .quantity(2)
                                .build()
                ))
                .build();

        // When
        OrderDTO order = orderService.createOrder(request);

        // Then
        assertThat(order).isNotNull();
        assertThat(order.getOrderNumber()).startsWith("ORD-");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getTotalAmount()).isEqualByComparingTo(
                testProduct.getPrice().multiply(BigDecimal.valueOf(2)));

        // Verify stock was decremented
        Product updatedProduct = productRepository.findById(testProduct.getId()).orElseThrow();
        assertThat(updatedProduct.getStock()).isEqualTo(initialStock - 2);
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when stock is too low")
    void shouldThrowWhenInsufficientStock() {
        // Given
        CreateOrderRequest request = CreateOrderRequest.builder()
                .userId(testUser.getId())
                .shippingAddress("456 Test Blvd")
                .items(List.of(
                        OrderItemRequest.builder()
                                .productId(testProduct.getId())
                                .quantity(999999) // way more than available stock
                                .build()
                ))
                .build();

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for invalid user")
    void shouldThrowForInvalidUser() {
        // Given
        CreateOrderRequest request = CreateOrderRequest.builder()
                .userId(99999L)
                .shippingAddress("789 Nowhere St")
                .items(List.of(
                        OrderItemRequest.builder()
                                .productId(testProduct.getId())
                                .quantity(1)
                                .build()
                ))
                .build();

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User");
    }

    @Test
    @DisplayName("Should cancel order and restore stock")
    void shouldCancelOrderAndRestoreStock() {
        // Given: Create an order first
        int initialStock = testProduct.getStock();
        int orderQuantity = 3;

        CreateOrderRequest request = CreateOrderRequest.builder()
                .userId(testUser.getId())
                .shippingAddress("Cancel Test Ave")
                .items(List.of(
                        OrderItemRequest.builder()
                                .productId(testProduct.getId())
                                .quantity(orderQuantity)
                                .build()
                ))
                .build();

        OrderDTO createdOrder = orderService.createOrder(request);

        // Verify stock was decremented
        Product afterOrder = productRepository.findById(testProduct.getId()).orElseThrow();
        assertThat(afterOrder.getStock()).isEqualTo(initialStock - orderQuantity);

        // When: Cancel the order
        OrderDTO cancelledOrder = orderService.cancelOrder(createdOrder.getId());

        // Then: Stock should be restored
        assertThat(cancelledOrder.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        Product afterCancel = productRepository.findById(testProduct.getId()).orElseThrow();
        assertThat(afterCancel.getStock()).isEqualTo(initialStock);
    }
}
