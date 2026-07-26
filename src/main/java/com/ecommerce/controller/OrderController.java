package com.ecommerce.controller;

import com.ecommerce.model.dto.*;
import com.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for order management.
 * Supports order creation with transactional stock management,
 * order cancellation, and daily sales reporting.
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order management endpoints")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Create order", description = "Create a new order with stock validation and decrement")
    public ResponseEntity<ApiResponse<OrderDTO>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        OrderDTO order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", order));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order", description = "Get order details with items and payment info")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @GetMapping
    @Operation(summary = "Get user orders", description = "Get paginated orders for a user (via X-User-Id header or query param)")
    public ResponseEntity<ApiResponse<PagedResponse<OrderSummaryDTO>>> getUserOrders(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long effectiveUserId = userId != null ? userId : (headerUserId != null ? headerUserId : 1L);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<OrderSummaryDTO> orders = orderService.getUserOrders(effectiveUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel order", description = "Cancel a pending/confirmed order and restore stock")
    public ResponseEntity<ApiResponse<OrderDTO>> cancelOrder(@PathVariable Long id) {
        OrderDTO order = orderService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", order));
    }

    @GetMapping("/report/daily")
    @Operation(summary = "Daily sales report", description = "Get daily order count and revenue for the past N days")
    public ResponseEntity<ApiResponse<List<DailyReportDTO>>> getDailyReport(
            @RequestParam(defaultValue = "30") int days) {
        List<DailyReportDTO> report = orderService.getDailyReport(days);
        return ResponseEntity.ok(ApiResponse.success(report));
    }
}
