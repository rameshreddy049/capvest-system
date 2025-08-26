package com.capvest.entity.workflow;

import com.capvest.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cvs_workflow_approvers")
@Getter
@Setter
public class WorkflowApprover extends BaseWorkflowEntity {
    
    public enum ApprovalStatus {
        PENDING,    // Waiting for approval
        APPROVED,   // Approved the step
        REJECTED,   // Rejected the step
        SKIPPED,    // Skipped (e.g., auto-approved based on rules)
        DELEGATED   // Delegated to another user
    }
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instance_id", nullable = false)
    private WorkflowInstance instance;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private WorkflowStep step;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalStatus status = ApprovalStatus.PENDING;
    
    @Column(columnDefinition = "TEXT")
    private String comments;
    
    @Column(name = "action_date")
    private LocalDateTime actionDate;
    
    // Business logic methods
    public boolean isPending() {
        return status == ApprovalStatus.PENDING;
    }
    
    public boolean isApproved() {
        return status == ApprovalStatus.APPROVED;
    }
    
    public boolean isRejected() {
        return status == ApprovalStatus.REJECTED;
    }
    
    public void approve(String comments) {
        this.status = ApprovalStatus.APPROVED;
        this.comments = comments;
        this.actionDate = LocalDateTime.now();
    }
    
    public void reject(String reason) {
        this.status = ApprovalStatus.REJECTED;
        this.comments = reason;
        this.actionDate = LocalDateTime.now();
    }
    
    public void skip(String reason) {
        this.status = ApprovalStatus.SKIPPED;
        this.comments = reason;
        this.actionDate = LocalDateTime.now();
    }
    
    public void delegate(User delegateTo, String reason) {
        // In a real implementation, you would create a new WorkflowApprover for the delegate
        // and update this one to show it was delegated
        this.status = ApprovalStatus.DELEGATED;
        this.comments = "Delegated to " + delegateTo.getUsername() + ". Reason: " + reason;
        this.actionDate = LocalDateTime.now();
    }
}
