package com.ecommerce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA Auditing for automatic population of
 * @CreatedDate and @LastModifiedDate fields.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    // Spring Data JPA auditing is enabled by this configuration.
    // Entities using @CreationTimestamp and @UpdateTimestamp from Hibernate
    // will automatically populate timestamps on persist and update.
}
