package com.capvest.service.workflow;

import com.capvest.dto.workflow.WorkflowDefinitionDTO;
import com.capvest.dto.workflow.WorkflowInstanceDTO;
import com.capvest.dto.workflow.WorkflowStepDTO;
import com.capvest.entity.User;
import com.capvest.entity.workflow.*;
import com.capvest.exception.ResourceNotFoundException;
import com.capvest.exception.WorkflowException;
import com.capvest.mapper.WorkflowMapper;
import com.capvest.repository.workflow.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowDefinitionRepository workflowDefinitionRepository;
    private final WorkflowStepRepository workflowStepRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowActionRepository workflowActionRepository;
    private final WorkflowApproverRepository workflowApproverRepository;
    private final WorkflowMapper workflowMapper;

    // Workflow Definition Methods
    
    @Override
    @Transactional
    public WorkflowDefinitionDTO createWorkflowDefinition(WorkflowDefinitionDTO workflowDefinitionDTO, User createdBy) {
        log.info("Creating new workflow definition: {}", workflowDefinitionDTO.getName());
        
        // Check if a workflow definition already exists for this entity type
        if (workflowDefinitionRepository.existsByEntityType(workflowDefinitionDTO.getEntityType())) {
            throw new WorkflowException("A workflow definition already exists for entity type: " + 
                workflowDefinitionDTO.getEntityType());
        }
        
        // Map DTO to entity
        WorkflowDefinition workflowDefinition = workflowMapper.toEntity(workflowDefinitionDTO);
        workflowDefinition.setCreatedBy(createdBy);
        
        // Save the workflow definition
        WorkflowDefinition savedDefinition = workflowDefinitionRepository.save(workflowDefinition);
        log.info("Created workflow definition with ID: {}", savedDefinition.getId());
        
        return workflowMapper.toDto(savedDefinition);
    }

    @Override
    @Transactional
    public WorkflowDefinitionDTO updateWorkflowDefinition(Long id, WorkflowDefinitionDTO workflowDefinitionDTO, User updatedBy) {
        log.info("Updating workflow definition with ID: {}", id);
        
        // Find the existing workflow definition
        WorkflowDefinition existingDefinition = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowDefinition", "id", id));
        
        // Check if the entity type is being changed
        if (!existingDefinition.getEntityType().equals(workflowDefinitionDTO.getEntityType()) &&
            workflowDefinitionRepository.existsByEntityType(workflowDefinitionDTO.getEntityType())) {
            throw new WorkflowException("A workflow definition already exists for entity type: " + 
                workflowDefinitionDTO.getEntityType());
        }
        
        // Update the workflow definition
        WorkflowDefinition updatedDefinition = workflowMapper.toEntity(workflowDefinitionDTO);
        updatedDefinition.setId(existingDefinition.getId());
        updatedDefinition.setCreatedBy(existingDefinition.getCreatedBy());
        updatedDefinition.setCreatedAt(existingDefinition.getCreatedAt());
        updatedDefinition.setUpdatedAt(LocalDateTime.now());
        
        // Save the updated workflow definition
        WorkflowDefinition savedDefinition = workflowDefinitionRepository.save(updatedDefinition);
        log.info("Updated workflow definition with ID: {}", savedDefinition.getId());
        
        return workflowMapper.toDto(savedDefinition);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowDefinitionDTO getWorkflowDefinition(Long id) {
        log.debug("Fetching workflow definition with ID: {}", id);
        
        return workflowDefinitionRepository.findById(id)
            .map(workflowMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowDefinition", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkflowDefinitionDTO> getAllWorkflowDefinitions(Pageable pageable) {
        log.debug("Fetching all workflow definitions");
        
        return workflowDefinitionRepository.findAll(pageable)
            .map(workflowMapper::toDto);
    }

    @Override
    @Transactional
    public void deleteWorkflowDefinition(Long id, User deletedBy) {
        log.info("Deleting workflow definition with ID: {}", id);
        
        // Find the workflow definition
        WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowDefinition", "id", id));
        
        // Check if the workflow definition is in use
        if (workflowInstanceRepository.existsByWorkflow(workflowDefinition)) {
            throw new WorkflowException("Cannot delete workflow definition with ID " + id + " because it is in use by workflow instances");
        }
        
        // Delete the workflow definition
        workflowDefinitionRepository.delete(workflowDefinition);
        log.info("Deleted workflow definition with ID: {}", id);
    }

    // Workflow Step Methods
    
    @Override
    @Transactional
    public WorkflowStepDTO addWorkflowStep(Long workflowDefinitionId, WorkflowStepDTO stepDTO, User createdBy) {
        log.info("Adding step to workflow definition with ID: {}", workflowDefinitionId);
        
        // Find the workflow definition
        WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(workflowDefinitionId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowDefinition", "id", workflowDefinitionId));
        
        // Map DTO to entity
        WorkflowStep workflowStep = workflowMapper.toEntity(stepDTO);
        workflowStep.setWorkflow(workflowDefinition);
        
        // Set the step order if not provided
        if (workflowStep.getStepOrder() <= 0) {
            int maxStepOrder = workflowStepRepository.findMaxStepOrder(workflowDefinition);
            workflowStep.setStepOrder(maxStepOrder + 1);
        } else {
            // Shift existing steps if needed
            workflowStepRepository.updateStepOrdersAfter(
                workflowDefinition, 
                workflowStep.getStepOrder(), 
                1
            );
        }
        
        // Save the workflow step
        WorkflowStep savedStep = workflowStepRepository.save(workflowStep);
        log.info("Added step with ID: {} to workflow definition with ID: {}", 
            savedStep.getId(), workflowDefinitionId);
        
        return workflowMapper.toDto(savedStep);
    }

    @Override
    @Transactional
    public WorkflowStepDTO updateWorkflowStep(Long stepId, WorkflowStepDTO stepDTO, User updatedBy) {
        log.info("Updating workflow step with ID: {}", stepId);
        
        // Find the existing workflow step
        WorkflowStep existingStep = workflowStepRepository.findById(stepId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowStep", "id", stepId));
        
        // Check if the step order is being changed
        if (stepDTO.getStepOrder() > 0 && stepDTO.getStepOrder() != existingStep.getStepOrder()) {
            // Remove the step from its current position
            workflowStepRepository.updateStepOrdersAfter(
                existingStep.getWorkflow(), 
                existingStep.getStepOrder(), 
                -1
            );
            
            // Add the step to its new position
            workflowStepRepository.updateStepOrdersAfter(
                existingStep.getWorkflow(), 
                stepDTO.getStepOrder(), 
                1
            );
        }
        
        // Update the workflow step
        WorkflowStep updatedStep = workflowMapper.toEntity(stepDTO);
        updatedStep.setId(existingStep.getId());
        updatedStep.setWorkflow(existingStep.getWorkflow());
        
        // Save the updated workflow step
        WorkflowStep savedStep = workflowStepRepository.save(updatedStep);
        log.info("Updated workflow step with ID: {}", savedStep.getId());
        
        return workflowMapper.toDto(savedStep);
    }

    @Override
    @Transactional
    public void removeWorkflowStep(Long stepId, User deletedBy) {
        log.info("Removing workflow step with ID: {}", stepId);
        
        // Find the workflow step
        WorkflowStep workflowStep = workflowStepRepository.findById(stepId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowStep", "id", stepId));
        
        // Check if the step is in use
        if (workflowActionRepository.existsByStep(workflowStep) || 
            workflowApproverRepository.existsByStep(workflowStep)) {
            throw new WorkflowException("Cannot delete workflow step with ID " + stepId + " because it is in use");
        }
        
        // Remove the step and update the order of remaining steps
        workflowStepRepository.delete(workflowStep);
        workflowStepRepository.updateStepOrdersAfter(
            workflowStep.getWorkflow(), 
            workflowStep.getStepOrder(), 
            -1
        );
        
        log.info("Removed workflow step with ID: {}", stepId);
    }

    // Workflow Instance Methods
    
    @Override
    @Transactional
    public WorkflowInstanceDTO startWorkflow(Long workflowDefinitionId, String entityType, Long entityId, User createdBy) {
        log.info("Starting workflow for entity: {} with ID: {}", entityType, entityId);
        
        // Check if there's already an active workflow for this entity
        if (workflowInstanceRepository.existsActiveForEntity(entityType, entityId)) {
            throw new WorkflowException("An active workflow already exists for entity: " + entityType + " with ID: " + entityId);
        }
        
        // Find the workflow definition
        WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(workflowDefinitionId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowDefinition", "id", workflowDefinitionId));
        
        // Create a new workflow instance
        WorkflowInstance workflowInstance = new WorkflowInstance();
        workflowInstance.setWorkflow(workflowDefinition);
        workflowInstance.setEntityType(entityType);
        workflowInstance.setEntityId(entityId);
        workflowInstance.setStatus(WorkflowStatus.DRAFT);
        workflowInstance.setCreatedBy(createdBy);
        
        // Save the workflow instance
        WorkflowInstance savedInstance = workflowInstanceRepository.save(workflowInstance);
        log.info("Started workflow with ID: {} for entity: {} with ID: {}", 
            savedInstance.getId(), entityType, entityId);
        
        // Create the initial action
        WorkflowAction action = WorkflowAction.createAction(
            savedInstance,
            null,
            WorkflowAction.ActionType.CREATE,
            createdBy,
            "Workflow started",
            null
        );
        workflowActionRepository.save(action);
        
        return workflowMapper.toDto(savedInstance);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowInstanceDTO getWorkflowInstance(Long id) {
        log.debug("Fetching workflow instance with ID: {}", id);
        
        return workflowInstanceRepository.findById(id)
            .map(workflowMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkflowInstanceDTO> getWorkflowInstancesForEntity(String entityType, Long entityId, Pageable pageable) {
        log.debug("Fetching workflow instances for entity: {} with ID: {}", entityType, entityId);
        
        return workflowInstanceRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId, pageable)
            .map(workflowMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkflowInstanceDTO> getMyWorkflowInstances(User user, WorkflowStatus status, Pageable pageable) {
        log.debug("Fetching workflow instances for user: {}", user.getUsername());
        
        if (status != null) {
            return workflowInstanceRepository.findByCreatedByAndStatus(user, status, pageable)
                .map(workflowMapper::toDto);
        } else {
            return workflowInstanceRepository.findByCreatedBy(user, pageable)
                .map(workflowMapper::toDto);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkflowInstanceDTO> getPendingApprovals(User user, Pageable pageable) {
        log.debug("Fetching pending approvals for user: {}", user.getUsername());
        
        return workflowInstanceRepository.findPendingForUserApproval(user.getId(), pageable)
            .map(workflowMapper::toDto);
    }

    // Workflow Action Methods
    
    @Override
    @Transactional
    public WorkflowInstanceDTO submitForApproval(Long instanceId, User user, String comments) {
        log.info("Submitting workflow instance with ID: {} for approval", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow can be submitted
        if (workflowInstance.getStatus() != WorkflowStatus.DRAFT) {
            throw new WorkflowException("Workflow instance is not in DRAFT status");
        }
        
        // Move to the first step
        workflowInstance.moveToNextStep();
        workflowInstanceRepository.save(workflowInstance);
        
        // Create an action
        WorkflowAction action = WorkflowAction.createAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            WorkflowAction.ActionType.UPDATE,
            user,
            comments != null ? comments : "Submitted for approval",
            null
        );
        workflowActionRepository.save(action);
        
        log.info("Submitted workflow instance with ID: {} for approval", instanceId);
        
        return workflowMapper.toDto(workflowInstance);
    }

    @Override
    @Transactional
    public WorkflowInstanceDTO approveStep(Long instanceId, User user, String comments) {
        log.info("Approving step for workflow instance with ID: {}", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow can be approved
        if (workflowInstance.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new WorkflowException("Workflow instance is not in PENDING_APPROVAL status");
        }
        
        // Check if the user can approve this step
        if (!canApproveStep(instanceId, user)) {
            throw new WorkflowException("User is not authorized to approve this step");
        }
        
        // Record the approval
        WorkflowApprover approver = workflowApproverRepository.findByInstanceAndStepAndUser(
            workflowInstance, 
            workflowInstance.getCurrentStep(), 
            user
        ).orElseThrow(() -> new WorkflowException("User is not an approver for this step"));
        
        approver.approve(comments);
        workflowApproverRepository.save(approver);
        
        // Create an action
        WorkflowAction action = WorkflowAction.createApprovalAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            user,
            comments
        );
        workflowActionRepository.save(action);
        
        // Check if all required approvals have been received
        if (workflowApproverRepository.countPendingApprovers(workflowInstance.getCurrentStep()) == 0) {
            // Move to the next step or complete the workflow
            workflowInstance.moveToNextStep();
            workflowInstanceRepository.save(workflowInstance);
            
            if (workflowInstance.getStatus() == WorkflowStatus.APPROVED) {
                log.info("Workflow instance with ID: {} has been fully approved", instanceId);
            } else {
                log.info("Workflow instance with ID: {} moved to next step", instanceId);
            }
        }
        
        return workflowMapper.toDto(workflowInstance);
    }

    @Override
    @Transactional
    public WorkflowInstanceDTO rejectStep(Long instanceId, User user, String comments) {
        log.info("Rejecting step for workflow instance with ID: {}", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow can be rejected
        if (workflowInstance.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new WorkflowException("Workflow instance is not in PENDING_APPROVAL status");
        }
        
        // Check if the user can reject this step
        if (!canApproveStep(instanceId, user)) {
            throw new WorkflowException("User is not authorized to reject this step");
        }
        
        // Record the rejection
        WorkflowApprover approver = workflowApproverRepository.findByInstanceAndStepAndUser(
            workflowInstance, 
            workflowInstance.getCurrentStep(), 
            user
        ).orElseThrow(() -> new WorkflowException("User is not an approver for this step"));
        
        approver.reject(comments);
        workflowApproverRepository.save(approver);
        
        // Create an action
        WorkflowAction action = WorkflowAction.createRejectionAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            user,
            comments
        );
        workflowActionRepository.save(action);
        
        // Update the workflow status
        workflowInstance.setStatus(WorkflowStatus.REJECTED);
        workflowInstance.setCompletedAt(LocalDateTime.now());
        workflowInstanceRepository.save(workflowInstance);
        
        log.info("Workflow instance with ID: {} has been rejected", instanceId);
        
        return workflowMapper.toDto(workflowInstance);
    }

    @Override
    @Transactional
    public WorkflowInstanceDTO returnToPreviousStep(Long instanceId, User user, String comments) {
        log.info("Returning workflow instance with ID: {} to previous step", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow can be returned
        if (workflowInstance.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new WorkflowException("Workflow instance is not in PENDING_APPROVAL status");
        }
        
        // Check if the user can return this step
        if (!canApproveStep(instanceId, user)) {
            throw new WorkflowException("User is not authorized to return this step");
        }
        
        // Record the return action
        WorkflowAction action = WorkflowAction.createAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            WorkflowAction.ActionType.RETURN,
            user,
            comments,
            null
        );
        workflowActionRepository.save(action);
        
        // Move to the previous step or to DRAFT if this is the first step
        if (workflowInstance.getCurrentStep().isFirstStep()) {
            workflowInstance.setStatus(WorkflowStatus.DRAFT);
            workflowInstance.setCurrentStep(null);
        } else {
            workflowInstance.moveToPreviousStep();
        }
        
        workflowInstanceRepository.save(workflowInstance);
        
        log.info("Workflow instance with ID: {} has been returned to previous step", instanceId);
        
        return workflowMapper.toDto(workflowInstance);
    }

    @Override
    @Transactional
    public WorkflowInstanceDTO cancelWorkflow(Long instanceId, User user, String comments) {
        log.info("Cancelling workflow instance with ID: {}", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow can be cancelled
        if (workflowInstance.getStatus().isTerminal()) {
            throw new WorkflowException("Workflow instance is already in a terminal state");
        }
        
        // Only the creator or an admin can cancel the workflow
        if (!workflowInstance.getCreatedBy().equals(user) && 
            !user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new WorkflowException("Only the creator or an admin can cancel this workflow");
        }
        
        // Create an action
        WorkflowAction action = WorkflowAction.createAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            WorkflowAction.ActionType.CANCEL,
            user,
            comments,
            null
        );
        workflowActionRepository.save(action);
        
        // Update the workflow status
        workflowInstance.setStatus(WorkflowStatus.CANCELLED);
        workflowInstance.setCompletedAt(LocalDateTime.now());
        workflowInstanceRepository.save(workflowInstance);
        
        log.info("Workflow instance with ID: {} has been cancelled", instanceId);
        
        return workflowMapper.toDto(workflowInstance);
    }

    @Override
    @Transactional
    public WorkflowInstanceDTO addComment(Long instanceId, User user, String comment) {
        log.info("Adding comment to workflow instance with ID: {}", instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Create a comment action
        WorkflowAction action = WorkflowAction.createAction(
            workflowInstance,
            workflowInstance.getCurrentStep(),
            WorkflowAction.ActionType.COMMENT,
            user,
            comment,
            null
        );
        workflowActionRepository.save(action);
        
        log.info("Added comment to workflow instance with ID: {}", instanceId);
        
        return workflowMapper.toDto(workflowInstance);
    }

    // Helper Methods
    
    @Override
    @Transactional(readOnly = true)
    public boolean canApproveStep(Long instanceId, User user) {
        log.debug("Checking if user: {} can approve step for workflow instance with ID: {}", 
            user.getUsername(), instanceId);
        
        // Find the workflow instance
        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
        
        // Check if the workflow is in a state that can be approved
        if (workflowInstance.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            return false;
        }
        
        // Check if the user is an approver for the current step
        return workflowApproverRepository.existsByInstanceAndStepAndUser(
            workflowInstance, 
            workflowInstance.getCurrentStep(), 
            user
        );
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowStatus getWorkflowStatus(String entityType, Long entityId) {
        log.debug("Getting workflow status for entity: {} with ID: {}", entityType, entityId);
        
        return workflowInstanceRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId)
            .stream()
            .findFirst()
            .map(WorkflowInstance::getStatus)
            .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEntityInWorkflow(String entityType, Long entityId) {
        log.debug("Checking if entity: {} with ID: {} is in a workflow", entityType, entityId);
        
        return workflowInstanceRepository.existsActiveForEntity(entityType, entityId);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkflowDefinitionDTO getWorkflowDefinitionForEntity(String entityType) {
        log.debug("Getting workflow definition for entity type: {}", entityType);
        
        return workflowDefinitionRepository.findByEntityType(entityType)
            .map(workflowMapper::toDto)
            .orElse(null);
    }
}
