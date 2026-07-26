package com.ecommerce.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Product entity with inventory management and category association.
 * 
 * Relationships:
 * - Many-to-One with Category
 */
@Entity
@Table(name = "products",
       indexes = {
           @Index(name = "idx_products_name", columnList = "name"),
           @Index(name = "idx_products_category", columnList = "category_id"),
           @Index(name = "idx_products_sku", columnList = "sku")
       })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    @Builder.Default
    private Integer stock = 0;

    @Column(unique = true, length = 50)
    private String sku;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // ---- Relationships ----

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // ---- Business Methods ----

    /**
     * Check if product is in stock.
     */
    public boolean isInStock() {
        return stock != null && stock > 0;
    }

    /**
     * Decrease stock by given quantity.
     * @throws IllegalArgumentException if insufficient stock
     */
    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (stock < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock for product '" + name + "'. Available: " + stock + ", Requested: " + quantity);
        }
        this.stock -= quantity;
    }

    /**
     * Increase stock by given quantity.
     */
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.stock += quantity;
    }
}
