package com.ecommerce.model.entity;

import com.ecommerce.model.enums.PaymentMethod;
import com.ecommerce.model.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Payment entity representing payment for an order.
 * Each order has exactly one payment (One-to-One).
 * 
 * Relationships:
 * - One-to-One with Order (owning side)
 */
@Entity
@Table(name = "payments",
       indexes = {
           @Index(name = "idx_payments_order", columnList = "order_id"),
           @Index(name = "idx_payments_txn", columnList = "transaction_id")
       })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "transaction_id", unique = true, length = 100)
    private String transactionId;

    // ---- Relationships ----

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // ---- Business Methods ----

    public boolean isCompleted() {
        return PaymentStatus.COMPLETED.equals(status);
    }

    public boolean isRefundable() {
        return PaymentStatus.COMPLETED.equals(status);
    }
}
