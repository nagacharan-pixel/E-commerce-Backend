package com.ecommerce.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache configuration using in-memory ConcurrentMapCacheManager.
 * Defines cache names for product catalog and category data.
 * 
 * In production, this could be replaced with Redis or EhCache.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String PRODUCTS_CACHE = "products";
    public static final String CATEGORIES_CACHE = "categories";
    public static final String PRODUCT_DETAIL_CACHE = "productDetail";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(
                PRODUCTS_CACHE,
                CATEGORIES_CACHE,
                PRODUCT_DETAIL_CACHE
        );
    }
}
