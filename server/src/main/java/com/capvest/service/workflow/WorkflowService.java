package com.capvest.service.workflow;

import com.capvest.dto.workflow.WorkflowDefinitionDTO;
import com.capvest.dto.workflow.WorkflowInstanceDTO;
import com.capvest.dto.workflow.WorkflowStepDTO;
import com.capvest.entity.User;
import com.capvest.entity.workflow.WorkflowInstance;
import com.capvest.entity.workflow.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for managing workflows.
 */
public interface WorkflowService {

    // Workflow Definition Methods
    
    /**
     * Create a new workflow definition
     * @param workflowDefinitionDTO The workflow definition data
     * @param createdBy The user creating the workflow
     * @return The created workflow definition
     */
    WorkflowDefinitionDTO createWorkflowDefinition(WorkflowDefinitionDTO workflowDefinitionDTO, User createdBy);
    
    /**
     * Update an existing workflow definition
     * @param id The ID of the workflow definition to update
     * @param workflowDefinitionDTO The updated workflow definition data
     * @param updatedBy The user updating the workflow
     * @return The updated workflow definition
     */
    WorkflowDefinitionDTO updateWorkflowDefinition(Long id, WorkflowDefinitionDTO workflowDefinitionDTO, User updatedBy);
    
    /**
     * Get a workflow definition by ID
     * @param id The ID of the workflow definition
     * @return The workflow definition
     */
    WorkflowDefinitionDTO getWorkflowDefinition(Long id);
    
    /**
     * Get all workflow definitions
     * @param pageable The pagination information
     * @return A page of workflow definitions
     */
    Page<WorkflowDefinitionDTO> getAllWorkflowDefinitions(Pageable pageable);
    
    /**
     * Delete a workflow definition
     * @param id The ID of the workflow definition to delete
     * @param deletedBy The user deleting the workflow
     */
    void deleteWorkflowDefinition(Long id, User deletedBy);
    
    // Workflow Step Methods
    
    /**
     * Add a step to a workflow definition
     * @param workflowDefinitionId The ID of the workflow definition
     * @param stepDTO The step data
     * @param createdBy The user adding the step
     * @return The created workflow step
     */
    WorkflowStepDTO addWorkflowStep(Long workflowDefinitionId, WorkflowStepDTO stepDTO, User createdBy);
    
    /**
     * Update a workflow step
     * @param stepId The ID of the step to update
     * @param stepDTO The updated step data
     * @param updatedBy The user updating the step
     * @return The updated workflow step
     */
    WorkflowStepDTO updateWorkflowStep(Long stepId, WorkflowStepDTO stepDTO, User updatedBy);
    
    /**
     * Remove a step from a workflow definition
     * @param stepId The ID of the step to remove
     * @param deletedBy The user removing the step
     */
    void removeWorkflowStep(Long stepId, User deletedBy);
    
    // Workflow Instance Methods
    
    /**
     * Start a new workflow instance
     * @param workflowDefinitionId The ID of the workflow definition
     * @param entityType The type of entity the workflow is for
     * @param entityId The ID of the entity
     * @param createdBy The user starting the workflow
     * @return The created workflow instance
     */
    WorkflowInstanceDTO startWorkflow(Long workflowDefinitionId, String entityType, Long entityId, User createdBy);
    
    /**
     * Get a workflow instance by ID
     * @param id The ID of the workflow instance
     * @return The workflow instance
     */
    WorkflowInstanceDTO getWorkflowInstance(Long id);
    
    /**
     * Get all workflow instances for a specific entity
     * @param entityType The type of entity
     * @param entityId The ID of the entity
     * @param pageable The pagination information
     * @return A page of workflow instances
     */
    Page<WorkflowInstanceDTO> getWorkflowInstancesForEntity(String entityType, Long entityId, Pageable pageable);
    
    /**
     * Get all workflow instances for the current user
     * @param user The current user
     * @param status The status of the workflow instances (optional)
     * @param pageable The pagination information
     * @return A page of workflow instances
     */
    Page<WorkflowInstanceDTO> getMyWorkflowInstances(User user, WorkflowStatus status, Pageable pageable);
    
    /**
     * Get all workflow instances pending the user's approval
     * @param user The current user
     * @param pageable The pagination information
     * @return A page of workflow instances
     */
    Page<WorkflowInstanceDTO> getPendingApprovals(User user, Pageable pageable);
    
    // Workflow Action Methods
    
    /**
     * Submit a workflow instance for approval
     * @param instanceId The ID of the workflow instance
     * @param user The user submitting the workflow
     * @param comments Optional comments
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO submitForApproval(Long instanceId, User user, String comments);
    
    /**
     * Approve a workflow step
     * @param instanceId The ID of the workflow instance
     * @param user The user approving the step
     * @param comments Optional comments
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO approveStep(Long instanceId, User user, String comments);
    
    /**
     * Reject a workflow step
     * @param instanceId The ID of the workflow instance
     * @param user The user rejecting the step
     * @param comments The reason for rejection
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO rejectStep(Long instanceId, User user, String comments);
    
    /**
     * Return a workflow to the previous step
     * @param instanceId The ID of the workflow instance
     * @param user The user returning the workflow
     * @param comments The reason for returning
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO returnToPreviousStep(Long instanceId, User user, String comments);
    
    /**
     * Cancel a workflow instance
     * @param instanceId The ID of the workflow instance
     * @param user The user cancelling the workflow
     * @param comments The reason for cancellation
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO cancelWorkflow(Long instanceId, User user, String comments);
    
    /**
     * Add a comment to a workflow instance
     * @param instanceId The ID of the workflow instance
     * @param user The user adding the comment
     * @param comment The comment text
     * @return The updated workflow instance
     */
    WorkflowInstanceDTO addComment(Long instanceId, User user, String comment);
    
    // Helper Methods
    
    /**
     * Check if a user can approve a workflow step
     * @param instanceId The ID of the workflow instance
     * @param user The user to check
     * @return true if the user can approve the step, false otherwise
     */
    boolean canApproveStep(Long instanceId, User user);
    
    /**
     * Get the current status of a workflow instance
     * @param entityType The type of entity
     * @param entityId The ID of the entity
     * @return The current workflow status, or null if no workflow exists
     */
    WorkflowStatus getWorkflowStatus(String entityType, Long entityId);
    
    /**
     * Check if an entity is in a workflow
     * @param entityType The type of entity
     * @param entityId The ID of the entity
     * @return true if the entity is in a workflow, false otherwise
     */
    boolean isEntityInWorkflow(String entityType, Long entityId);
    
    /**
     * Get the workflow definition for an entity type
     * @param entityType The type of entity
     * @return The workflow definition, or null if not found
     */
    WorkflowDefinitionDTO getWorkflowDefinitionForEntity(String entityType);
}
