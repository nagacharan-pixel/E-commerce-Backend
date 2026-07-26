package com.ecommerce.repository;

import com.ecommerce.model.entity.Category;
import com.ecommerce.model.entity.Order;
import com.ecommerce.model.entity.OrderItem;
import com.ecommerce.model.entity.Product;
import com.ecommerce.model.entity.User;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for OrderRepository.
 * Tests complex joins, date range queries, and reporting queries.
 */
@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Create test user
        testUser = User.builder()
                .username("testuser_" + System.nanoTime())
                .email("test_" + System.nanoTime() + "@example.com")
                .password("password123")
                .firstName("Test")
                .lastName("User")
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();
        testUser = entityManager.persistAndFlush(testUser);

        // Create test category and product
        Category category = new Category();
        category.setName("Test Cat " + System.nanoTime());
        category = entityManager.persistAndFlush(category);

        testProduct = Product.builder()
                .name("Test Product " + System.nanoTime())
                .price(new BigDecimal("99.99"))
                .stock(100)
                .category(category)
                .isActive(true)
                .build();
        testProduct = entityManager.persistAndFlush(testProduct);
    }

    @Test
    @DisplayName("Should create order with items")
    void shouldCreateOrderWithItems() {
        // Given
        Order order = Order.builder()
                .orderNumber("TEST-ORD-" + System.nanoTime())
                .user(testUser)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("199.98"))
                .shippingAddress("123 Test St")
                .build();

        OrderItem item = OrderItem.builder()
                .product(testProduct)
                .quantity(2)
                .unitPrice(new BigDecimal("99.99"))
                .subtotal(new BigDecimal("199.98"))
                .build();
        order.addOrderItem(item);

        // When
        Order saved = entityManager.persistAndFlush(order);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getOrderItems()).hasSize(1);
        assertThat(saved.getOrderItems().get(0).getOrder()).isEqualTo(saved);
    }

    @Test
    @DisplayName("Should find orders by user ID with pagination")
    void shouldFindByUserId() {
        // Given
        Order order1 = createTestOrder("FIND-ORD-1-" + System.nanoTime());
        Order order2 = createTestOrder("FIND-ORD-2-" + System.nanoTime());
        entityManager.persistAndFlush(order1);
        entityManager.persistAndFlush(order2);

        // When
        Page<Order> results = orderRepository.findByUserId(testUser.getId(), PageRequest.of(0, 10));

        // Then
        assertThat(results.getContent()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("Should find order by order number with user (JOIN FETCH)")
    void shouldFindByOrderNumberWithUser() {
        // Given
        String orderNumber = "FETCH-ORD-" + System.nanoTime();
        Order order = createTestOrder(orderNumber);
        entityManager.persistAndFlush(order);

        // When
        Optional<Order> found = orderRepository.findByOrderNumberWithUser(orderNumber);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getOrderNumber()).isEqualTo(orderNumber);
        assertThat(found.get().getUser()).isNotNull();
        assertThat(found.get().getUser().getUsername()).isEqualTo(testUser.getUsername());
    }

    @Test
    @DisplayName("Should find order with full details")
    void shouldFindByIdWithDetails() {
        // Given
        Order order = createTestOrder("DETAIL-ORD-" + System.nanoTime());

        OrderItem item = OrderItem.builder()
                .product(testProduct)
                .quantity(1)
                .unitPrice(testProduct.getPrice())
                .subtotal(testProduct.getPrice())
                .build();
        order.addOrderItem(item);
        order = entityManager.persistAndFlush(order);

        // When
        Optional<Order> found = orderRepository.findByIdWithDetails(order.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUser()).isNotNull();
        assertThat(found.get().getOrderItems()).isNotEmpty();
        assertThat(found.get().getOrderItems().get(0).getProduct()).isNotNull();
    }

    @Test
    @DisplayName("Should find orders by status")
    void shouldFindByStatus() {
        // Given
        Order pending = createTestOrder("STATUS-P-" + System.nanoTime());
        pending.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(pending);

        // When
        List<Order> results = orderRepository.findByStatus(OrderStatus.PENDING);

        // Then
        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(o -> o.getStatus() == OrderStatus.PENDING);
    }

    // Helper method
    private Order createTestOrder(String orderNumber) {
        return Order.builder()
                .orderNumber(orderNumber)
                .user(testUser)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("99.99"))
                .shippingAddress("123 Test Street")
                .build();
    }
}
