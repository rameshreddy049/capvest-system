package com.capvest.controller.workflow;

import com.capvest.dto.workflow.WorkflowDefinitionDTO;
import com.capvest.dto.workflow.WorkflowInstanceDTO;
import com.capvest.dto.workflow.WorkflowStepDTO;
import com.capvest.entity.User;
import com.capvest.service.workflow.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing workflows.
 */
@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    // Workflow Definition Endpoints

    /**
     * Create a new workflow definition
     */
    @PostMapping("/definitions")
    public ResponseEntity<WorkflowDefinitionDTO> createWorkflowDefinition(
            @Valid @RequestBody WorkflowDefinitionDTO workflowDefinitionDTO,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowDefinitionDTO result = workflowService.createWorkflowDefinition(workflowDefinitionDTO, currentUser);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    /**
     * Update an existing workflow definition
     */
    @PutMapping("/definitions/{id}")
    public ResponseEntity<WorkflowDefinitionDTO> updateWorkflowDefinition(
            @PathVariable Long id,
            @Valid @RequestBody WorkflowDefinitionDTO workflowDefinitionDTO,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowDefinitionDTO result = workflowService.updateWorkflowDefinition(id, workflowDefinitionDTO, currentUser);
        return ResponseEntity.ok(result);
    }

    /**
     * Get a workflow definition by ID
     */
    @GetMapping("/definitions/{id}")
    public ResponseEntity<WorkflowDefinitionDTO> getWorkflowDefinition(@PathVariable Long id) {
        WorkflowDefinitionDTO result = workflowService.getWorkflowDefinition(id);
        return ResponseEntity.ok(result);
    }

    /**
     * Get all workflow definitions with pagination
     */
    @GetMapping("/definitions")
    public ResponseEntity<Page<WorkflowDefinitionDTO>> getAllWorkflowDefinitions(
            @PageableDefault(sort = "name") Pageable pageable) {
        
        Page<WorkflowDefinitionDTO> result = workflowService.getAllWorkflowDefinitions(pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Delete a workflow definition
     */
    @DeleteMapping("/definitions/{id}")
    public ResponseEntity<Void> deleteWorkflowDefinition(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        
        workflowService.deleteWorkflowDefinition(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // Workflow Step Endpoints

    /**
     * Add a step to a workflow definition
     */
    @PostMapping("/definitions/{workflowDefinitionId}/steps")
    public ResponseEntity<WorkflowStepDTO> addWorkflowStep(
            @PathVariable Long workflowDefinitionId,
            @Valid @RequestBody WorkflowStepDTO stepDTO,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowStepDTO result = workflowService.addWorkflowStep(workflowDefinitionId, stepDTO, currentUser);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    /**
     * Update a workflow step
     */
    @PutMapping("/steps/{stepId}")
    public ResponseEntity<WorkflowStepDTO> updateWorkflowStep(
            @PathVariable Long stepId,
            @Valid @RequestBody WorkflowStepDTO stepDTO,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowStepDTO result = workflowService.updateWorkflowStep(stepId, stepDTO, currentUser);
        return ResponseEntity.ok(result);
    }

    /**
     * Remove a step from a workflow definition
     */
    @DeleteMapping("/steps/{stepId}")
    public ResponseEntity<Void> removeWorkflowStep(
            @PathVariable Long stepId,
            @AuthenticationPrincipal User currentUser) {
        
        workflowService.removeWorkflowStep(stepId, currentUser);
        return ResponseEntity.noContent().build();
    }

    // Workflow Instance Endpoints

    /**
     * Start a new workflow instance
     */
    @PostMapping("/instances")
    public ResponseEntity<WorkflowInstanceDTO> startWorkflow(
            @RequestParam Long workflowDefinitionId,
            @RequestParam String entityType,
            @RequestParam Long entityId,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.startWorkflow(workflowDefinitionId, entityType, entityId, currentUser);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    /**
     * Get a workflow instance by ID
     */
    @GetMapping("/instances/{id}")
    public ResponseEntity<WorkflowInstanceDTO> getWorkflowInstance(@PathVariable Long id) {
        WorkflowInstanceDTO result = workflowService.getWorkflowInstance(id);
        return ResponseEntity.ok(result);
    }

    /**
     * Get all workflow instances for a specific entity
     */
    @GetMapping("/instances/entity")
    public ResponseEntity<Page<WorkflowInstanceDTO>> getWorkflowInstancesForEntity(
            @RequestParam String entityType,
            @RequestParam Long entityId,
            @PageableDefault(sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        
        Page<WorkflowInstanceDTO> result = workflowService.getWorkflowInstancesForEntity(entityType, entityId, pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Get workflow instances for the current user
     */
    @GetMapping("/instances/my")
    public ResponseEntity<Page<WorkflowInstanceDTO>> getMyWorkflowInstances(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) String status,
            @PageableDefault(sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        
        Page<WorkflowInstanceDTO> result = workflowService.getMyWorkflowInstances(
            currentUser, 
            status != null ? com.capvest.entity.workflow.WorkflowStatus.valueOf(status) : null, 
            pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Get workflow instances pending the current user's approval
     */
    @GetMapping("/instances/pending-approval")
    public ResponseEntity<Page<WorkflowInstanceDTO>> getPendingApprovals(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        
        Page<WorkflowInstanceDTO> result = workflowService.getPendingApprovals(currentUser, pageable);
        return ResponseEntity.ok(result);
    }

    // Workflow Action Endpoints

    /**
     * Submit a workflow instance for approval
     */
    @PostMapping("/instances/{id}/submit")
    public ResponseEntity<WorkflowInstanceDTO> submitForApproval(
            @PathVariable Long id,
            @RequestParam(required = false) String comments,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.submitForApproval(id, currentUser, comments);
        return ResponseEntity.ok(result);
    }

    /**
     * Approve a workflow step
     */
    @PostMapping("/instances/{id}/approve")
    public ResponseEntity<WorkflowInstanceDTO> approveStep(
            @PathVariable Long id,
            @RequestParam(required = false) String comments,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.approveStep(id, currentUser, comments);
        return ResponseEntity.ok(result);
    }

    /**
     * Reject a workflow step
     */
    @PostMapping("/instances/{id}/reject")
    public ResponseEntity<WorkflowInstanceDTO> rejectStep(
            @PathVariable Long id,
            @RequestParam String comments,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.rejectStep(id, currentUser, comments);
        return ResponseEntity.ok(result);
    }

    /**
     * Return a workflow to the previous step
     */
    @PostMapping("/instances/{id}/return")
    public ResponseEntity<WorkflowInstanceDTO> returnToPreviousStep(
            @PathVariable Long id,
            @RequestParam String comments,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.returnToPreviousStep(id, currentUser, comments);
        return ResponseEntity.ok(result);
    }

    /**
     * Cancel a workflow instance
     */
    @PostMapping("/instances/{id}/cancel")
    public ResponseEntity<WorkflowInstanceDTO> cancelWorkflow(
            @PathVariable Long id,
            @RequestParam String comments,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.cancelWorkflow(id, currentUser, comments);
        return ResponseEntity.ok(result);
    }

    /**
     * Add a comment to a workflow instance
     */
    @PostMapping("/instances/{id}/comments")
    public ResponseEntity<WorkflowInstanceDTO> addComment(
            @PathVariable Long id,
            @RequestParam String comment,
            @AuthenticationPrincipal User currentUser) {
        
        WorkflowInstanceDTO result = workflowService.addComment(id, currentUser, comment);
        return ResponseEntity.ok(result);
    }

    // Helper Endpoints

    /**
     * Check if the current user can approve a workflow step
     */
    @GetMapping("/instances/{id}/can-approve")
    public ResponseEntity<Boolean> canApproveStep(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        
        boolean canApprove = workflowService.canApproveStep(id, currentUser);
        return ResponseEntity.ok(canApprove);
    }

    /**
     * Get the workflow status for an entity
     */
    @GetMapping("/status")
    public ResponseEntity<String> getWorkflowStatus(
            @RequestParam String entityType,
            @RequestParam Long entityId) {
        
        com.capvest.entity.workflow.WorkflowStatus status = workflowService.getWorkflowStatus(entityType, entityId);
        return ResponseEntity.ok(status != null ? status.name() : "NO_WORKFLOW");
    }

    /**
     * Check if an entity is in a workflow
     */
    @GetMapping("/check-entity")
    public ResponseEntity<Boolean> isEntityInWorkflow(
            @RequestParam String entityType,
            @RequestParam Long entityId) {
        
        boolean isInWorkflow = workflowService.isEntityInWorkflow(entityType, entityId);
        return ResponseEntity.ok(isInWorkflow);
    }

    /**
     * Get the workflow definition for an entity type
     */
    @GetMapping("/definitions/entity-type/{entityType}")
    public ResponseEntity<WorkflowDefinitionDTO> getWorkflowDefinitionForEntity(
            @PathVariable String entityType) {
        
        WorkflowDefinitionDTO result = workflowService.getWorkflowDefinitionForEntity(entityType);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }
}
