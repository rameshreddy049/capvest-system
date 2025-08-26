package com.capvest.entity.workflow;

/**
 * Represents the types of actions that can be performed on a workflow instance.
 */
public enum WorkflowActionType {
    /**
     * The workflow was submitted for approval.
     */
    SUBMITTED,
    
    /**
     * The workflow step was approved.
     */
    APPROVED,
    
    /**
     * The workflow step was rejected.
     */
    REJECTED,
    
    /**
     * The workflow was returned to a previous step.
     */
    RETURNED,
    
    /**
     * The workflow was cancelled.
     */
    CANCELLED,
    
    /**
     * A comment was added to the workflow.
     */
    COMMENTED;
    
    /**
     * Gets the display name of the action type.
     * @return A user-friendly display name
     */
    public String getDisplayName() {
        return this.name().charAt(0) + this.name().substring(1).toLowerCase().replace("_", " ");
    }
}
