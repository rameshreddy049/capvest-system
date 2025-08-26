package com.capvest.entity.workflow;

/**
 * Represents the possible statuses of an approver in a workflow step.
 */
public enum ApproverStatus {
    /**
     * The approver has not yet taken any action on the workflow.
     */
    PENDING,
    
    /**
     * The approver has approved the workflow step.
     */
    APPROVED,
    
    /**
     * The approver has rejected the workflow step.
     */
    REJECTED,
    
    /**
     * The approver was skipped (e.g., if approval is not required from all approvers).
     */
    SKIPPED;
    
    /**
     * Checks if the status is a terminal state (APPROVED, REJECTED, or SKIPPED).
     * @return true if the status is terminal, false otherwise
     */
    public boolean isTerminal() {
        return this != PENDING;
    }
    
    /**
     * Gets the display name of the status.
     * @return A user-friendly display name
     */
    public String getDisplayName() {
        return this.name().charAt(0) + this.name().substring(1).toLowerCase();
    }
}
