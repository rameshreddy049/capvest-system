package com.capvest.entity.workflow;

import com.capvest.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cvs_workflow_definitions")
@Getter
@Setter
public class WorkflowDefinition extends BaseWorkflowEntity {
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;
    
    @Column(name = "requires_approval", nullable = false)
    private boolean requiresApproval = true;
    
    @Column(name = "min_approvals", nullable = false)
    private int minApprovals = 1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkflowStep> steps = new ArrayList<>();
    
    @OneToMany(mappedBy = "workflow")
    private List<WorkflowInstance> instances = new ArrayList<>();
    
    // Helper methods
    public void addStep(WorkflowStep step) {
        steps.add(step);
        step.setWorkflow(this);
    }
    
    public void removeStep(WorkflowStep step) {
        steps.remove(step);
        step.setWorkflow(null);
    }
    
    // Business logic methods
    public boolean isActive() {
        return isActive && !Boolean.TRUE.equals(getDeletedAt() != null);
    }
    
    public boolean canBeDeleted() {
        return instances == null || instances.isEmpty() || 
               instances.stream().noneMatch(instance -> 
                   instance.getStatus() != WorkflowStatus.CANCELLED && 
                   instance.getStatus() != WorkflowStatus.REJECTED
               );
    }
}
