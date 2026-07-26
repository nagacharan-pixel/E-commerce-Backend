package com.ecommerce.service;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.*;
import com.ecommerce.model.entity.*;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for order management with full transactional support.
 * 
 * Key transactional behavior:
 * - createOrder(): Atomically validates stock, decrements inventory, creates order + items, calculates total
 * - cancelOrder(): Atomically restores stock and updates order status
 * 
 * If any step fails (e.g., insufficient stock), the entire transaction rolls back.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a new order with transactional stock management.
     * 
     * Transaction flow:
     * 1. Validate user exists
     * 2. For each item: validate product, check stock, decrement stock
     * 3. Create order and order items
     * 4. Calculate total
     * 5. Save order
     * 
     * If any step fails, the entire transaction rolls back.
     */
    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        log.info("Creating order for user ID: {}", request.getUserId());

        // 1. Validate user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        // 2. Generate order number
        String orderNumber = generateOrderNumber();

        // 3. Create order
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .build();

        // 4. Process each item: validate stock and create order items
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemRequest.getProductId()));

            // Check stock availability
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        product.getId(), product.getStock(), itemRequest.getQuantity());
            }

            // Decrement stock
            product.decreaseStock(itemRequest.getQuantity());
            productRepository.save(product);
            log.debug("Stock updated: Product {} ({} → {})",
                    product.getId(), product.getStock() + itemRequest.getQuantity(), product.getStock());

            // Create order item with price snapshot
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())))
                    .build();

            order.addOrderItem(orderItem);
        }

        // 5. Calculate total and save
        order.setTotalAmount(order.calculateTotal());
        Order savedOrder = orderRepository.save(order);

        log.info("Order created: {} | Items: {} | Total: ${}",
                orderNumber, savedOrder.getOrderItems().size(), savedOrder.getTotalAmount());

        return mapToDTO(savedOrder);
    }

    /**
     * Get order by ID with full details (user, items, products).
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        return mapToDTO(order);
    }

    /**
     * Get orders for a specific user with pagination.
     */
    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryDTO> getUserOrders(Long userId, Pageable pageable) {
        log.debug("Fetching orders for user: {}", userId);

        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        Page<OrderSummaryDTO> page = orderRepository.findByUserId(userId, pageable)
                .map(this::mapToSummaryDTO);
        return PagedResponse.from(page);
    }

    /**
     * Cancel an order and restore stock.
     * Only PENDING and CONFIRMED orders can be cancelled.
     */
    @Transactional
    public OrderDTO cancelOrder(Long id) {
        log.info("Cancelling order ID: {}", id);

        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        if (!order.isCancellable()) {
            throw new IllegalArgumentException(
                    "Order cannot be cancelled. Current status: " + order.getStatus());
        }

        // Restore stock for each item
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
            log.debug("Stock restored: Product {} (+{})", product.getId(), item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        log.info("Order cancelled: {}", order.getOrderNumber());

        return mapToDTO(saved);
    }

    /**
     * Get daily order report for the specified number of past days.
     */
    @Transactional(readOnly = true)
    public List<DailyReportDTO> getDailyReport(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        log.debug("Generating daily report from: {}", startDate);

        return orderRepository.getDailyOrderReport(startDate).stream()
                .map(row -> DailyReportDTO.builder()
                        .orderDate(row[0] != null ? row[0].toString() : "N/A")
                        .totalOrders(row[1] != null ? ((Number) row[1]).longValue() : 0L)
                        .totalRevenue(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO)
                        .build())
                .collect(Collectors.toList());
    }

    // ---- Helper Methods ----

    private String generateOrderNumber() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = orderRepository.count() + 1;
        return String.format("ORD-%s-%03d", datePrefix, count);
    }

    private OrderDTO mapToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        PaymentDTO paymentDTO = null;
        if (order.getPayment() != null) {
            Payment payment = order.getPayment();
            paymentDTO = PaymentDTO.builder()
                    .id(payment.getId())
                    .orderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .paymentMethod(payment.getPaymentMethod())
                    .amount(payment.getAmount())
                    .status(payment.getStatus())
                    .transactionId(payment.getTransactionId())
                    .createdAt(payment.getCreatedAt())
                    .updatedAt(payment.getUpdatedAt())
                    .build();
        }

        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUser().getId())
                .userName(order.getUser().getFullName())
                .items(itemDTOs)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .payment(paymentDTO)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderSummaryDTO mapToSummaryDTO(Order order) {
        return OrderSummaryDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .itemCount(order.getOrderItems().size())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
