package com.capvest.entity.workflow;

import com.capvest.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cvs_workflow_instances")
@Getter
@Setter
public class WorkflowInstance extends BaseWorkflowEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private WorkflowDefinition workflow;
    
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;
    
    @Column(name = "entity_id", nullable = false)
    private Long entityId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_step_id")
    private WorkflowStep currentStep;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkflowStatus status = WorkflowStatus.DRAFT;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @OneToMany(mappedBy = "instance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowAction> actions = new ArrayList<>();
    
    @OneToMany(mappedBy = "instance")
    private List<WorkflowApprover> approvers = new ArrayList<>();
    
    // Helper methods
    public void addAction(WorkflowAction action) {
        actions.add(action);
        action.setInstance(this);
    }
    
    public void removeAction(WorkflowAction action) {
        actions.remove(action);
        action.setInstance(null);
    }
    
    public void addApprover(WorkflowApprover approver) {
        approvers.add(approver);
        approver.setInstance(this);
    }
    
    public void removeApprover(WorkflowApprover approver) {
        approvers.remove(approver);
        approver.setInstance(null);
    }
    
    // Business logic methods
    public boolean isActive() {
        return status == WorkflowStatus.DRAFT || 
               status == WorkflowStatus.PENDING_APPROVAL ||
               status == WorkflowStatus.APPROVED;
    }
    
    public boolean isCompleted() {
        return status == WorkflowStatus.APPROVED || 
               status == WorkflowStatus.REJECTED ||
               status == WorkflowStatus.CANCELLED;
    }
    
    public boolean canBeApproved() {
        return status == WorkflowStatus.PENDING_APPROVAL || 
               status == WorkflowStatus.DRAFT;
    }
    
    public boolean canBeRejected() {
        return status == WorkflowStatus.PENDING_APPROVAL;
    }
    
    public boolean canBeCancelled() {
        return !isCompleted();
    }
    
    public void moveToNextStep() {
        if (currentStep == null) {
            // Start the workflow
            WorkflowStep firstStep = workflow.getSteps().stream()
                    .filter(WorkflowStep::isFirstStep)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No steps defined in workflow"));
            
            setCurrentStep(firstStep);
            setStatus(WorkflowStatus.PENDING_APPROVAL);
        } else if (currentStep.isLastStep()) {
            // Complete the workflow
            setStatus(WorkflowStatus.APPROVED);
            setCompletedAt(LocalDateTime.now());
            setCurrentStep(null);
        } else {
            // Move to next step
            WorkflowStep nextStep = currentStep.getNextStep();
            if (nextStep == null) {
                throw new IllegalStateException("No next step available");
            }
            setCurrentStep(nextStep);
            setStatus(WorkflowStatus.PENDING_APPROVAL);
        }
    }
    
    public void moveToPreviousStep() {
        if (currentStep == null) {
            throw new IllegalStateException("No current step to move from");
        }
        
        if (currentStep.isFirstStep()) {
            throw new IllegalStateException("Already at the first step");
        }
        
        WorkflowStep previousStep = currentStep.getPreviousStep();
        if (previousStep == null) {
            throw new IllegalStateException("No previous step available");
        }
        
        setCurrentStep(previousStep);
        setStatus(WorkflowStatus.PENDING_APPROVAL);
    }
}
