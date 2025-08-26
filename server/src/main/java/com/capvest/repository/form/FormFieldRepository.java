package com.capvest.repository.form;

import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for form field configuration
 */
@Repository
public interface FormFieldRepository extends JpaRepository<FormField, Long> {
    
    /**
     * Find all fields for a form configuration
     * @param formConfig The form configuration
     * @return List of form fields
     */
    List<FormField> findByFormConfig(FormConfig formConfig);
    
    /**
     * Find all active fields for a form configuration
     * @param formConfig The form configuration
     * @param isActive Whether the fields should be active
     * @return List of form fields
     */
    List<FormField> findByFormConfigAndIsActive(FormConfig formConfig, boolean isActive);
    
    /**
     * Find a field by form configuration and field name
     * @param formConfig The form configuration
     * @param fieldName The field name
     * @return Optional containing the form field if found
     */
    Optional<FormField> findByFormConfigAndFieldName(FormConfig formConfig, String fieldName);
    
    /**
     * Check if a field with the given name exists for a form configuration
     * @param formConfig The form configuration
     * @param fieldName The field name
     * @return true if the field exists, false otherwise
     */
    boolean existsByFormConfigAndFieldName(FormConfig formConfig, String fieldName);
    
    /**
     * Check if a field with the given name exists for a form configuration (excluding the given ID)
     * @param formConfig The form configuration
     * @param fieldName The field name
     * @param id The ID to exclude
     * @return true if the field exists, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FormField f WHERE f.formConfig = :formConfig AND f.fieldName = :fieldName AND f.id != :id")
    boolean existsByFormConfigAndFieldNameAndIdNot(
        @Param("formConfig") FormConfig formConfig, 
        @Param("fieldName") String fieldName, 
        @Param("id") Long id
    );
    
    /**
     * Find all fields for a form configuration ordered by display order
     * @param formConfig The form configuration
     * @return List of form fields ordered by display order
     */
    @Query("SELECT f FROM FormField f WHERE f.formConfig = :formConfig ORDER BY f.displayOrder ASC")
    List<FormField> findByFormConfigOrderByDisplayOrderAsc(@Param("formConfig") FormConfig formConfig);
    
    /**
     * Find all fields for a form configuration and group name ordered by display order
     * @param formConfig The form configuration
     * @param groupName The group name
     * @return List of form fields in the group ordered by display order
     */
    @Query("SELECT f FROM FormField f WHERE f.formConfig = :formConfig AND f.groupName = :groupName ORDER BY f.displayOrder ASC")
    List<FormField> findByFormConfigAndGroupNameOrderByDisplayOrderAsc(
        @Param("formConfig") FormConfig formConfig, 
        @Param("groupName") String groupName
    );
}
