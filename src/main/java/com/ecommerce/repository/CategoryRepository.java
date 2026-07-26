package com.ecommerce.repository;

import com.ecommerce.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Category entity.
 * Supports hierarchical category queries.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Root categories (no parent)
    List<Category> findByParentIsNull();

    // Child categories of a given parent
    List<Category> findByParentId(Long parentId);

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    // Fetch category with its children eagerly
    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.children WHERE c.id = :id")
    Optional<Category> findByIdWithChildren(@Param("id") Long id);

    // Fetch all root categories with children
    @Query("SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.children WHERE c.parent IS NULL")
    List<Category> findRootCategoriesWithChildren();
}
