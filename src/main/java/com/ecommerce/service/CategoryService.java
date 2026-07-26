package com.ecommerce.service;

import com.ecommerce.config.CacheConfig;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.dto.CategoryDTO;
import com.ecommerce.model.entity.Category;
import com.ecommerce.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for category management with hierarchical structure support.
 */
@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Get all categories as a flat list.
     */
    @Transactional(readOnly = true)
    @Cacheable(CacheConfig.CATEGORIES_CACHE)
    public List<CategoryDTO> getAllCategories() {
        log.debug("Fetching all categories");
        return categoryRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get root categories with their children (hierarchical view).
     */
    @Transactional(readOnly = true)
    public List<CategoryDTO> getRootCategoriesWithChildren() {
        log.debug("Fetching root categories with children");
        return categoryRepository.findRootCategoriesWithChildren().stream()
                .map(this::mapToDTOWithChildren)
                .collect(Collectors.toList());
    }

    /**
     * Get category by ID.
     */
    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findByIdWithChildren(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return mapToDTOWithChildren(category);
    }

    /**
     * Create a new category.
     */
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public CategoryDTO createCategory(String name, String description, Long parentId) {
        log.info("Creating category: {}", name);

        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException("Category", "name", name);
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Category", "id", parentId));
            category.setParent(parent);
        }

        Category saved = categoryRepository.save(category);
        log.info("Category created with ID: {}", saved.getId());
        return mapToDTO(saved);
    }

    /**
     * Update an existing category.
     */
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public CategoryDTO updateCategory(Long id, String name, String description) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (name != null && !name.equals(category.getName())) {
            if (categoryRepository.existsByName(name)) {
                throw new DuplicateResourceException("Category", "name", name);
            }
            category.setName(name);
        }
        if (description != null) {
            category.setDescription(description);
        }

        Category updated = categoryRepository.save(category);
        log.info("Category updated: {}", updated.getId());
        return mapToDTO(updated);
    }

    // ---- Mapping Helpers ----

    private CategoryDTO mapToDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .parentName(category.getParent() != null ? category.getParent().getName() : null)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    private CategoryDTO mapToDTOWithChildren(Category category) {
        CategoryDTO dto = mapToDTO(category);
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            dto.setChildren(category.getChildren().stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList()));
        } else {
            dto.setChildren(Collections.emptyList());
        }
        return dto;
    }
}
