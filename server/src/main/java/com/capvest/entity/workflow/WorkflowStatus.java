package com.capvest.entity.workflow;

/**
 * Represents the possible statuses of a workflow instance.
 */
public enum WorkflowStatus {
    /**
     * Initial state when the workflow is created but not yet submitted for approval.
     * The entity can be modified in this state.
     */
    DRAFT,
    
    /**
     * The workflow is waiting for approval from the current approver(s).
     * The entity cannot be modified in this state.
     */
    PENDING_APPROVAL,
    
    /**
     * The workflow has been approved by all required approvers.
     * The entity is now considered active/approved.
     */
    APPROVED,
    
    /**
     * The workflow has been rejected by an approver.
     * The entity should be reviewed and resubmitted if needed.
     */
    REJECTED,
    
    /**
     * The workflow has been cancelled by the creator or an administrator.
     * The entity should not be processed further.
     */
    CANCELLED,
    
    /**
     * The workflow has been completed successfully.
     * This is a terminal state.
     */
    COMPLETED;
    
    /**
     * Checks if the workflow is in an active state (DRAFT or PENDING_APPROVAL).
     * @return true if the workflow is active, false otherwise
     */
    public boolean isActive() {
        return this == DRAFT || this == PENDING_APPROVAL;
    }
    
    /**
     * Checks if the workflow is in a terminal state (APPROVED, REJECTED, CANCELLED, or COMPLETED).
     * @return true if the workflow is in a terminal state, false otherwise
     */
    public boolean isTerminal() {
        return this == APPROVED || this == REJECTED || this == CANCELLED || this == COMPLETED;
    }
    
    /**
     * Checks if the workflow can be modified in its current state.
     * @return true if the workflow can be modified, false otherwise
     */
    public boolean isEditable() {
        return this == DRAFT;
    }
    
    /**
     * Gets the display name of the status.
     * @return A user-friendly display name
     */
    public String getDisplayName() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
}
