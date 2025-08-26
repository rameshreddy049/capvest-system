package com.capvest.service.form;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for managing form configurations
 */
public interface FormConfigService {
    
    /**
     * Create a new form configuration
     * @param formConfigDTO The form configuration data
     * @param createdBy The user creating the form configuration
     * @return The created form configuration
     */
    FormConfigDTO createFormConfig(FormConfigDTO formConfigDTO, User createdBy);
    
    /**
     * Update an existing form configuration
     * @param id The ID of the form configuration to update
     * @param formConfigDTO The updated form configuration data
     * @param updatedBy The user updating the form configuration
     * @return The updated form configuration
     */
    FormConfigDTO updateFormConfig(Long id, FormConfigDTO formConfigDTO, User updatedBy);
    
    /**
     * Get a form configuration by ID
     * @param id The ID of the form configuration
     * @return The form configuration
     */
    FormConfigDTO getFormConfigById(Long id);
    
    /**
     * Get a form configuration by code
     * @param code The code of the form configuration
     * @return The form configuration
     */
    FormConfigDTO getFormConfigByCode(String code);
    
    /**
     * Get a form configuration by entity type
     * @param entityType The entity type
     * @return The form configuration
     */
    FormConfigDTO getFormConfigByEntityType(String entityType);
    
    /**
     * Get all form configurations
     * @param pageable The pagination information
     * @return A page of form configurations
     */
    Page<FormConfigDTO> getAllFormConfigs(Pageable pageable);
    
    /**
     * Delete a form configuration
     * @param id The ID of the form configuration to delete
     * @param deletedBy The user deleting the form configuration
     */
    void deleteFormConfig(Long id, User deletedBy);
    
    /**
     * Add a field to a form configuration
     * @param formConfigId The ID of the form configuration
     * @param fieldDTO The field data
     * @param createdBy The user adding the field
     * @return The added field
     */
    FormFieldDTO addFormField(Long formConfigId, FormFieldDTO fieldDTO, User createdBy);
    
    /**
     * Update a form field
     * @param fieldId The ID of the field to update
     * @param fieldDTO The updated field data
     * @param updatedBy The user updating the field
     * @return The updated field
     */
    FormFieldDTO updateFormField(Long fieldId, FormFieldDTO fieldDTO, User updatedBy);
    
    /**
     * Remove a field from a form configuration
     * @param fieldId The ID of the field to remove
     * @param deletedBy The user removing the field
     */
    void removeFormField(Long fieldId, User deletedBy);
    
    /**
     * Get all fields for a form configuration
     * @param formConfigId The ID of the form configuration
     * @return List of form fields
     */
    List<FormFieldDTO> getFormFields(Long formConfigId);
    
    /**
     * Get all fields for a form configuration by entity type
     * @param entityType The entity type
     * @return List of form fields
     */
    List<FormFieldDTO> getFormFieldsByEntityType(String entityType);
    
    /**
     * Check if a form configuration exists for the given entity type
     * @param entityType The entity type
     * @return true if a form configuration exists, false otherwise
     */
    boolean existsByEntityType(String entityType);
}
