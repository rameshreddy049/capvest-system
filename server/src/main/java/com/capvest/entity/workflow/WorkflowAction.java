package com.capvest.entity.workflow;

import com.capvest.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cvs_workflow_actions")
@Getter
@Setter
public class WorkflowAction extends BaseWorkflowEntity {
    
    public enum ActionType {
        CREATE,     // Initial creation of the workflow
        UPDATE,     // Any update to the entity
        APPROVE,    // Approval of a step
        REJECT,     // Rejection of a step
        RETURN,     // Return to previous step
        CANCEL,     // Cancellation of the workflow
        DELEGATE,   // Delegation to another user
        COMMENT,    // Just adding a comment
        SYSTEM      // System-generated action
    }
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instance_id", nullable = false)
    private WorkflowInstance instance;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private WorkflowStep step;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 20)
    private ActionType actionType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;
    
    @Column(columnDefinition = "TEXT")
    private String comments;
    
    @Column(name = "action_data", columnDefinition = "JSONB")
    private String actionData; // JSON string containing additional action data
    
    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate = LocalDateTime.now();
    
    // Business logic methods
    public boolean isApproval() {
        return actionType == ActionType.APPROVE;
    }
    
    public boolean isRejection() {
        return actionType == ActionType.REJECT;
    }
    
    public boolean isSystemAction() {
        return actionType == ActionType.SYSTEM;
    }
    
    // Factory methods for common actions
    public static WorkflowAction createAction(
            WorkflowInstance instance,
            WorkflowStep step,
            ActionType actionType,
            User performedBy,
            String comments,
            Object actionData) {
        
        WorkflowAction action = new WorkflowAction();
        action.setInstance(instance);
        action.setStep(step);
        action.setActionType(actionType);
        action.setPerformedBy(performedBy);
        action.setComments(comments);
        
        if (actionData != null) {
            // In a real implementation, you would use a JSON serializer here
            // For now, we'll just convert to string
            action.setActionData(actionData.toString());
        }
        
        return action;
    }
    
    public static WorkflowAction createApprovalAction(
            WorkflowInstance instance,
            WorkflowStep step,
            User approvedBy,
            String comments) {
        
        return createAction(
            instance,
            step,
            ActionType.APPROVE,
            approvedBy,
            comments,
            null
        );
    }
    
    public static WorkflowAction createRejectionAction(
            WorkflowInstance instance,
            WorkflowStep step,
            User rejectedBy,
            String reason) {
        
        return createAction(
            instance,
            step,
            ActionType.REJECT,
            rejectedBy,
            reason,
            null
        );
    }
}
