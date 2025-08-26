package com.capvest.repository.form;

import com.capvest.entity.form.FormConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for form configuration
 */
@Repository
public interface FormConfigRepository extends JpaRepository<FormConfig, Long> {
    
    /**
     * Find form configuration by code
     * @param code The form configuration code
     * @return Optional containing the form configuration if found
     */
    Optional<FormConfig> findByCode(String code);
    
    /**
     * Find form configuration by entity type
     * @param entityType The entity type
     * @return Optional containing the form configuration if found
     */
    Optional<FormConfig> findByEntityType(String entityType);
    
    /**
     * Check if a form configuration exists for the given entity type
     * @param entityType The entity type
     * @return true if a form configuration exists, false otherwise
     */
    boolean existsByEntityType(String entityType);
    
    /**
     * Check if a form configuration with the given code exists (excluding the given ID)
     * @param code The form configuration code
     * @param id The ID to exclude
     * @return true if a form configuration exists, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FormConfig f WHERE f.code = :code AND f.id != :id")
    boolean existsByCodeAndIdNot(@Param("code") String code, @Param("id") Long id);
    
    /**
     * Check if a form configuration with the given entity type exists (excluding the given ID)
     * @param entityType The entity type
     * @param id The ID to exclude
     * @return true if a form configuration exists, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FormConfig f WHERE f.entityType = :entityType AND f.id != :id")
    boolean existsByEntityTypeAndIdNot(@Param("entityType") String entityType, @Param("id") Long id);
}
