package com.ecommerce.repository;

import com.ecommerce.model.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Product entity with pagination, filtering, and custom queries.
 * Demonstrates JPQL, native queries, and JOIN FETCH for N+1 prevention.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ---- Derived Query Methods ----

    Page<Product> findByIsActiveTrue(Pageable pageable);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    // ---- JPQL Queries ----

    // Search products by name (case-insensitive LIKE)
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) AND p.isActive = true")
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);

    // Filter by price range
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   Pageable pageable);

    // Filter by category and price range
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId " +
           "AND p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true")
    Page<Product> findByCategoryAndPriceRange(@Param("categoryId") Long categoryId,
                                              @Param("minPrice") BigDecimal minPrice,
                                              @Param("maxPrice") BigDecimal maxPrice,
                                              Pageable pageable);

    // Fetch product with category (prevent N+1)
    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id")
    Optional<Product> findByIdWithCategory(@Param("id") Long id);

    // Active products with category (paged) - uses countQuery for pagination
    @Query(value = "SELECT p FROM Product p JOIN FETCH p.category WHERE p.isActive = true",
           countQuery = "SELECT COUNT(p) FROM Product p WHERE p.isActive = true")
    Page<Product> findAllActiveWithCategory(Pageable pageable);

    // ---- Native Query ----

    // Top selling products (by total quantity ordered)
    @Query(value = """
        SELECT p.id, p.name, p.price, COALESCE(SUM(oi.quantity), 0) as total_sold
        FROM products p
        LEFT JOIN order_items oi ON p.id = oi.product_id
        WHERE p.is_active = true
        GROUP BY p.id, p.name, p.price
        ORDER BY total_sold DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> findTopSellingProducts(@Param("limit") int limit);

    // Count products by category
    @Query("SELECT p.category.name, COUNT(p) FROM Product p WHERE p.isActive = true GROUP BY p.category.name")
    List<Object[]> countProductsByCategory();
}
