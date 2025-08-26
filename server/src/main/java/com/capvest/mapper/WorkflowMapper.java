package com.capvest.mapper;

import com.capvest.dto.workflow.WorkflowDefinitionDTO;
import com.capvest.dto.workflow.WorkflowInstanceDTO;
import com.capvest.dto.workflow.WorkflowStepDTO;
import com.capvest.entity.workflow.WorkflowDefinition;
import com.capvest.entity.workflow.WorkflowInstance;
import com.capvest.entity.workflow.WorkflowStep;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for converting between workflow entities and DTOs.
 */
@Mapper(componentModel = "spring")
public interface WorkflowMapper {

    WorkflowMapper INSTANCE = Mappers.getMapper(WorkflowMapper.class);

    // WorkflowDefinition mappings
    
    /**
     * Convert a WorkflowDefinition entity to a WorkflowDefinitionDTO.
     *
     * @param workflowDefinition the entity to convert
     * @return the DTO
     */
    @Mapping(target = "createdBy", expression = "java(workflowDefinition.getCreatedBy() != null ? workflowDefinition.getCreatedBy().getUsername() : null)")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    WorkflowDefinitionDTO toDto(WorkflowDefinition workflowDefinition);
    
    /**
     * Convert a WorkflowDefinitionDTO to a WorkflowDefinition entity.
     *
     * @param workflowDefinitionDTO the DTO to convert
     * @return the entity
     */
    @Mapping(target = "createdBy", ignore = true) // Will be set in the service layer
    @Mapping(target = "steps", ignore = true) // Will be handled separately
    @Mapping(target = "instances", ignore = true) // Will be handled separately
    @Mapping(target = "createdAt", ignore = true) // Will be set by JPA
    @Mapping(target = "updatedAt", ignore = true) // Will be set by JPA
    @Mapping(target = "deletedAt", ignore = true) // Will be set by JPA
    WorkflowDefinition toEntity(WorkflowDefinitionDTO workflowDefinitionDTO);
    
    // WorkflowStep mappings
    
    /**
     * Convert a WorkflowStep entity to a WorkflowStepDTO.
     *
     * @param workflowStep the entity to convert
     * @return the DTO
     */
    @Mapping(target = "workflowId", source = "workflow.id")
    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleName", source = "role.name")
    WorkflowStepDTO toDto(WorkflowStep workflowStep);
    
    /**
     * Convert a WorkflowStepDTO to a WorkflowStep entity.
     *
     * @param workflowStepDTO the DTO to convert
     * @return the entity
     */
    @Mapping(target = "workflow", ignore = true) // Will be set in the service layer
    @Mapping(target = "role", ignore = true) // Will be set in the service layer
    @Mapping(target = "actions", ignore = true) // Will be handled separately
    @Mapping(target = "approvers", ignore = true) // Will be handled separately
    @Mapping(target = "createdAt", ignore = true) // Will be set by JPA
    @Mapping(target = "updatedAt", ignore = true) // Will be set by JPA
    @Mapping(target = "deletedAt", ignore = true) // Will be set by JPA
    WorkflowStep toEntity(WorkflowStepDTO workflowStepDTO);
    
    // WorkflowInstance mappings
    
    /**
     * Convert a WorkflowInstance entity to a WorkflowInstanceDTO.
     *
     * @param workflowInstance the entity to convert
     * @return the DTO
     */
    @Mapping(target = "workflowId", source = "workflow.id")
    @Mapping(target = "workflowName", source = "workflow.name")
    @Mapping(target = "currentStepId", source = "currentStep.id")
    @Mapping(target = "currentStepName", source = "currentStep.stepName")
    @Mapping(target = "createdBy", expression = "java(workflowInstance.getCreatedBy() != null ? workflowInstance.getCreatedBy().getUsername() : null)")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "completedAt", source = "completedAt")
    WorkflowInstanceDTO toDto(WorkflowInstance workflowInstance);
    
    /**
     * Convert a WorkflowInstanceDTO to a WorkflowInstance entity.
     *
     * @param workflowInstanceDTO the DTO to convert
     * @return the entity
     */
    @Mapping(target = "workflow", ignore = true) // Will be set in the service layer
    @Mapping(target = "currentStep", ignore = true) // Will be set in the service layer
    @Mapping(target = "createdBy", ignore = true) // Will be set in the service layer
    @Mapping(target = "actions", ignore = true) // Will be handled separately
    @Mapping(target = "approvers", ignore = true) // Will be handled separately
    @Mapping(target = "createdAt", ignore = true) // Will be set by JPA
    @Mapping(target = "updatedAt", ignore = true) // Will be set by JPA
    @Mapping(target = "deletedAt", ignore = true) // Will be set by JPA
    WorkflowInstance toEntity(WorkflowInstanceDTO workflowInstanceDTO);
    
    // Update methods for partial updates
    
    /**
     * Update a WorkflowDefinition entity from a DTO.
     *
     * @param dto the DTO with updated values
     * @param entity the entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "instances", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateWorkflowDefinitionFromDto(WorkflowDefinitionDTO dto, @MappingTarget WorkflowDefinition entity);
    
    /**
     * Update a WorkflowStep entity from a DTO.
     *
     * @param dto the DTO with updated values
     * @param entity the entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "workflow", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "actions", ignore = true)
    @Mapping(target = "approvers", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateWorkflowStepFromDto(WorkflowStepDTO dto, @MappingTarget WorkflowStep entity);
    
    /**
     * Update a WorkflowInstance entity from a DTO.
     *
     * @param dto the DTO with updated values
     * @param entity the entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "workflow", ignore = true)
    @Mapping(target = "currentStep", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "actions", ignore = true)
    @Mapping(target = "approvers", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateWorkflowInstanceFromDto(WorkflowInstanceDTO dto, @MappingTarget WorkflowInstance entity);
}
