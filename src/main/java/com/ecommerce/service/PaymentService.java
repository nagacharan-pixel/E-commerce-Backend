package com.ecommerce.service;

import com.ecommerce.exception.PaymentFailedException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.PaymentDTO;
import com.ecommerce.model.dto.ProcessPaymentRequest;
import com.ecommerce.model.entity.Order;
import com.ecommerce.model.entity.Payment;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.PaymentStatus;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for payment processing with transactional guarantees.
 * 
 * On successful payment:
 * - Payment status → COMPLETED
 * - Order status → CONFIRMED
 * 
 * On refund:
 * - Payment status → REFUNDED
 * - Order status → REFUNDED
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Process payment for an order.
     * Creates a payment record and updates order status to CONFIRMED.
     */
    @Transactional
    public PaymentDTO processPayment(ProcessPaymentRequest request) {
        log.info("Processing payment for order ID: {}", request.getOrderId());

        // Validate order exists
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));

        // Check if payment already exists
        if (paymentRepository.existsByOrderId(order.getId())) {
            throw new PaymentFailedException("Payment already exists for order: " + order.getOrderNumber());
        }

        // Validate order is in PENDING status
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new PaymentFailedException(
                    "Cannot process payment. Order status is: " + order.getStatus());
        }

        // Simulate payment processing (in production, integrate with payment gateway)
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        // Create payment record
        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .amount(order.getTotalAmount())
                .status(PaymentStatus.COMPLETED)
                .transactionId(transactionId)
                .build();

        Payment saved = paymentRepository.save(payment);

        // Update order status to CONFIRMED
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        log.info("Payment completed: {} | Transaction: {} | Amount: ${}",
                order.getOrderNumber(), transactionId, order.getTotalAmount());

        return mapToDTO(saved, order);
    }

    /**
     * Get payment by ID.
     */
    @Transactional(readOnly = true)
    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findByIdWithOrder(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));
        return mapToDTO(payment, payment.getOrder());
    }

    /**
     * Get payment by order ID.
     */
    @Transactional(readOnly = true)
    public PaymentDTO getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", orderId));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return mapToDTO(payment, order);
    }

    /**
     * Refund a payment.
     * Updates both payment and order status to REFUNDED.
     */
    @Transactional
    public PaymentDTO refundPayment(Long paymentId) {
        log.info("Processing refund for payment ID: {}", paymentId);

        Payment payment = paymentRepository.findByIdWithOrder(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        if (!payment.isRefundable()) {
            throw new PaymentFailedException(
                    "Payment cannot be refunded. Current status: " + payment.getStatus());
        }

        // Update payment status
        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        // Update order status
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.REFUNDED);
        orderRepository.save(order);

        log.info("Refund completed for payment: {} | Order: {}",
                paymentId, order.getOrderNumber());

        return mapToDTO(payment, order);
    }

    // ---- Mapping Helper ----

    private PaymentDTO mapToDTO(Payment payment, Order order) {
        return PaymentDTO.builder()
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
}
