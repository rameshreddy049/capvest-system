package com.capvest.service.form;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.dto.mapper.FormConfigMapper;
import com.capvest.entity.User;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import com.capvest.exception.ResourceAlreadyExistsException;
import com.capvest.exception.ResourceNotFoundException;
import com.capvest.repository.form.FormConfigRepository;
import com.capvest.repository.form.FormFieldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the FormConfigService interface
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FormConfigServiceImpl implements FormConfigService {

    private final FormConfigRepository formConfigRepository;
    private final FormFieldRepository formFieldRepository;
    private final FormConfigMapper formConfigMapper;

    @Override
    @Transactional
    public FormConfigDTO createFormConfig(FormConfigDTO formConfigDTO, User createdBy) {
        log.info("Creating new form configuration: {}", formConfigDTO.getName());
        
        // Check if a form config already exists for this entity type
        if (formConfigRepository.existsByEntityType(formConfigDTO.getEntityType())) {
            throw new ResourceAlreadyExistsException("FormConfig", "entityType", formConfigDTO.getEntityType());
        }
        
        // Check if a form config with this code already exists
        if (formConfigRepository.findByCode(formConfigDTO.getCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("FormConfig", "code", formConfigDTO.getCode());
        }
        
        // Map DTO to entity
        FormConfig formConfig = formConfigMapper.toEntity(formConfigDTO);
        formConfig.setCreatedBy(createdBy != null ? createdBy.getId() : null);
        
        // Save the form configuration
        FormConfig savedConfig = formConfigRepository.save(formConfig);
        log.info("Created form configuration with ID: {}", savedConfig.getId());
        
        return formConfigMapper.toDto(savedConfig);
    }

    @Override
    @Transactional
    public FormConfigDTO updateFormConfig(Long id, FormConfigDTO formConfigDTO, User updatedBy) {
        log.info("Updating form configuration with ID: {}", id);
        
        // Find the existing form config
        FormConfig existingConfig = formConfigRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "id", id));
        
        // Check if the entity type is being changed and if it conflicts with another form config
        if (!existingConfig.getEntityType().equals(formConfigDTO.getEntityType()) &&
            formConfigRepository.existsByEntityTypeAndIdNot(formConfigDTO.getEntityType(), id)) {
            throw new ResourceAlreadyExistsException("FormConfig", "entityType", formConfigDTO.getEntityType());
        }
        
        // Check if the code is being changed and if it conflicts with another form config
        if (!existingConfig.getCode().equals(formConfigDTO.getCode()) &&
            formConfigRepository.existsByCodeAndIdNot(formConfigDTO.getCode(), id)) {
            throw new ResourceAlreadyExistsException("FormConfig", "code", formConfigDTO.getCode());
        }
        
        // Update the form config
        FormConfig updatedConfig = formConfigMapper.toEntity(formConfigDTO);
        updatedConfig.setId(existingConfig.getId());
        updatedConfig.setCreatedBy(existingConfig.getCreatedBy());
        updatedConfig.setCreatedAt(existingConfig.getCreatedAt());
        updatedConfig.setUpdatedBy(updatedBy != null ? updatedBy.getId() : null);
        
        // Save the updated form config
        FormConfig savedConfig = formConfigRepository.save(updatedConfig);
        log.info("Updated form configuration with ID: {}", savedConfig.getId());
        
        return formConfigMapper.toDto(savedConfig);
    }

    @Override
    @Transactional(readOnly = true)
    public FormConfigDTO getFormConfigById(Long id) {
        log.debug("Fetching form configuration with ID: {}", id);
        
        return formConfigRepository.findById(id)
            .map(formConfigMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public FormConfigDTO getFormConfigByCode(String code) {
        log.debug("Fetching form configuration with code: {}", code);
        
        return formConfigRepository.findByCode(code)
            .map(formConfigMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "code", code));
    }

    @Override
    @Transactional(readOnly = true)
    public FormConfigDTO getFormConfigByEntityType(String entityType) {
        log.debug("Fetching form configuration for entity type: {}", entityType);
        
        return formConfigRepository.findByEntityType(entityType)
            .map(formConfigMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "entityType", entityType));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FormConfigDTO> getAllFormConfigs(Pageable pageable) {
        log.debug("Fetching all form configurations");
        
        return formConfigRepository.findAll(pageable)
            .map(formConfigMapper::toDto);
    }

    @Override
    @Transactional
    public void deleteFormConfig(Long id, User deletedBy) {
        log.info("Deleting form configuration with ID: {}", id);
        
        // Check if the form config exists
        if (!formConfigRepository.existsById(id)) {
            throw new ResourceNotFoundException("FormConfig", "id", id);
        }
        
        // Delete the form config (cascade delete will handle the fields)
        formConfigRepository.deleteById(id);
        log.info("Deleted form configuration with ID: {}", id);
    }

    @Override
    @Transactional
    public FormFieldDTO addFormField(Long formConfigId, FormFieldDTO fieldDTO, User createdBy) {
        log.info("Adding field '{}' to form configuration with ID: {}", fieldDTO.getFieldName(), formConfigId);
        
        // Find the form config
        FormConfig formConfig = formConfigRepository.findById(formConfigId)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "id", formConfigId));
        
        // Check if a field with this name already exists for this form config
        if (formFieldRepository.existsByFormConfigAndFieldName(formConfig, fieldDTO.getFieldName())) {
            throw new ResourceAlreadyExistsException("FormField", "fieldName", fieldDTO.getFieldName());
        }
        
        // Map DTO to entity
        FormField formField = formConfigMapper.toFieldEntity(fieldDTO);
        formField.setFormConfig(formConfig);
        formField.setCreatedBy(createdBy != null ? createdBy.getId() : null);
        
        // Save the form field
        FormField savedField = formFieldRepository.save(formField);
        log.info("Added field '{}' with ID: {} to form configuration with ID: {}", 
            savedField.getFieldName(), savedField.getId(), formConfigId);
        
        return formConfigMapper.toFieldDto(savedField);
    }

    @Override
    @Transactional
    public FormFieldDTO updateFormField(Long fieldId, FormFieldDTO fieldDTO, User updatedBy) {
        log.info("Updating form field with ID: {}", fieldId);
        
        // Find the existing field
        FormField existingField = formFieldRepository.findById(fieldId)
            .orElseThrow(() -> new ResourceNotFoundException("FormField", "id", fieldId));
        
        // Check if the field name is being changed and if it conflicts with another field in the same form
        if (!existingField.getFieldName().equals(fieldDTO.getFieldName()) &&
            formFieldRepository.existsByFormConfigAndFieldNameAndIdNot(
                existingField.getFormConfig(), fieldDTO.getFieldName(), fieldId)) {
            throw new ResourceAlreadyExistsException("FormField", "fieldName", fieldDTO.getFieldName());
        }
        
        // Update the field
        FormField updatedField = formConfigMapper.toFieldEntity(fieldDTO);
        updatedField.setId(existingField.getId());
        updatedField.setFormConfig(existingField.getFormConfig());
        updatedField.setCreatedBy(existingField.getCreatedBy());
        updatedField.setCreatedAt(existingField.getCreatedAt());
        updatedField.setUpdatedBy(updatedBy != null ? updatedBy.getId() : null);
        
        // Save the updated field
        FormField savedField = formFieldRepository.save(updatedField);
        log.info("Updated form field with ID: {}", savedField.getId());
        
        return formConfigMapper.toFieldDto(savedField);
    }

    @Override
    @Transactional
    public void removeFormField(Long fieldId, User deletedBy) {
        log.info("Removing form field with ID: {}", fieldId);
        
        // Check if the field exists
        if (!formFieldRepository.existsById(fieldId)) {
            throw new ResourceNotFoundException("FormField", "id", fieldId);
        }
        
        // Delete the field
        formFieldRepository.deleteById(fieldId);
        log.info("Removed form field with ID: {}", fieldId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormFieldDTO> getFormFields(Long formConfigId) {
        log.debug("Fetching all fields for form configuration with ID: {}", formConfigId);
        
        // Check if the form config exists
        if (!formConfigRepository.existsById(formConfigId)) {
            throw new ResourceNotFoundException("FormConfig", "id", formConfigId);
        }
        
        return formFieldRepository.findByFormConfigOrderByDisplayOrderAsc(formConfigId)
            .stream()
            .map(formConfigMapper::toFieldDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormFieldDTO> getFormFieldsByEntityType(String entityType) {
        log.debug("Fetching all fields for entity type: {}", entityType);
        
        // Find the form config by entity type
        FormConfig formConfig = formConfigRepository.findByEntityType(entityType)
            .orElseThrow(() -> new ResourceNotFoundException("FormConfig", "entityType", entityType));
        
        return formFieldRepository.findByFormConfigOrderByDisplayOrderAsc(formConfig)
            .stream()
            .map(formConfigMapper::toFieldDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEntityType(String entityType) {
        return formConfigRepository.existsByEntityType(entityType);
    }
}
