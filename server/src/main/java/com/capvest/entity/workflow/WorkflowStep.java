package com.capvest.entity.workflow;

import com.capvest.entity.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cvs_workflow_steps")
@Getter
@Setter
public class WorkflowStep extends BaseWorkflowEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private WorkflowDefinition workflow;
    
    @Column(name = "step_name", nullable = false, length = 100)
    private String stepName;
    
    @Column(name = "step_order", nullable = false)
    private int stepOrder;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    
    @Column(name = "is_approval_required", nullable = false)
    private boolean isApprovalRequired = true;
    
    @Column(name = "can_edit", nullable = false)
    private boolean canEdit = true;
    
    @Column(name = "is_mandatory", nullable = false)
    private boolean isMandatory = true;
    
    @OneToMany(mappedBy = "step", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowAction> actions = new ArrayList<>();
    
    @OneToMany(mappedBy = "step")
    private List<WorkflowApprover> approvers = new ArrayList<>();
    
    // Helper methods
    public void addAction(WorkflowAction action) {
        actions.add(action);
        action.setStep(this);
    }
    
    public void removeAction(WorkflowAction action) {
        actions.remove(action);
        action.setStep(null);
    }
    
    public void addApprover(WorkflowApprover approver) {
        approvers.add(approver);
        approver.setStep(this);
    }
    
    public void removeApprover(WorkflowApprover approver) {
        approvers.remove(approver);
        approver.setStep(null);
    }
    
    // Business logic methods
    public boolean isFirstStep() {
        return stepOrder == 1;
    }
    
    public boolean isLastStep() {
        if (workflow == null || workflow.getSteps() == null) {
            return true;
        }
        return stepOrder == workflow.getSteps().size();
    }
    
    public WorkflowStep getNextStep() {
        if (workflow == null || workflow.getSteps() == null || isLastStep()) {
            return null;
        }
        return workflow.getSteps().stream()
                .filter(step -> step.getStepOrder() == this.stepOrder + 1)
                .findFirst()
                .orElse(null);
    }
    
    public WorkflowStep getPreviousStep() {
        if (workflow == null || workflow.getSteps() == null || isFirstStep()) {
            return null;
        }
        return workflow.getSteps().stream()
                .filter(step -> step.getStepOrder() == this.stepOrder - 1)
                .findFirst()
                .orElse(null);
    }
}
