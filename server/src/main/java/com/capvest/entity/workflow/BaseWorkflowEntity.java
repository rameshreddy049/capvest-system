package com.capvest.entity.workflow;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseWorkflowEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    protected LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    protected LocalDateTime updatedAt;
    
    @Column(name = "is_active", nullable = false)
    protected boolean isActive = true;
    
    @Column(name = "deleted_at")
    protected LocalDateTime deletedAt;
    
    @PreRemove
    private void preRemove() {
        this.deletedAt = LocalDateTime.now();
    }
}
