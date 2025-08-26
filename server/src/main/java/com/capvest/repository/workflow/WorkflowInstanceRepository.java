package com.capvest.repository.workflow;

import com.capvest.entity.User;
import com.capvest.entity.workflow.WorkflowInstance;
import com.capvest.entity.workflow.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {
    
    /**
     * Find workflow instance by entity type and entity ID
     * @param entityType The entity type
     * @param entityId The entity ID
     * @return Optional containing the workflow instance if found
     */
    Optional<WorkflowInstance> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    /**
     * Find all workflow instances for a specific entity
     * @param entityType The entity type
     * @param entityId The entity ID
     * @return List of workflow instances for the entity
     */
    List<WorkflowInstance> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);
    
    /**
     * Find workflow instances by status
     * @param status The workflow status
     * @return List of workflow instances with the given status
     */
    List<WorkflowInstance> findByStatus(WorkflowStatus status);
    
    /**
     * Find workflow instances by status with pagination
     * @param status The workflow status
     * @param pageable The pagination information
     * @return Page of workflow instances with the given status
     */
    Page<WorkflowInstance> findByStatus(WorkflowStatus status, Pageable pageable);
    
    /**
     * Find workflow instances by creator
     * @param createdBy The user who created the workflow
     * @return List of workflow instances created by the user
     */
    List<WorkflowInstance> findByCreatedBy(User createdBy);
    
    /**
     * Find workflow instances by creator with pagination
     * @param createdBy The user who created the workflow
     * @param pageable The pagination information
     * @return Page of workflow instances created by the user
     */
    Page<WorkflowInstance> findByCreatedBy(User createdBy, Pageable pageable);
    
    /**
     * Find workflow instances that are currently pending approval
     * @param currentUserId The ID of the current user
     * @param pageable The pagination information
     * @return Page of workflow instances pending approval by the user
     */
    @Query("""
        SELECT DISTINCT wi FROM WorkflowInstance wi 
        JOIN wi.approvers wa 
        WHERE wa.user.id = :currentUserId 
        AND wa.status = 'PENDING' 
        AND wi.status = 'PENDING_APPROVAL'
    """)
    Page<WorkflowInstance> findPendingForUserApproval(
        @Param("currentUserId") Long currentUserId, 
        Pageable pageable
    );
    
    /**
     * Count workflow instances by status
     * @param status The workflow status
     * @return The count of workflow instances with the given status
     */
    long countByStatus(WorkflowStatus status);
    
    /**
     * Count workflow instances by creator and status
     * @param createdBy The user who created the workflow
     * @param status The workflow status
     * @return The count of workflow instances
     */
    long countByCreatedByAndStatus(User createdBy, WorkflowStatus status);
    
    /**
     * Find workflow instances that were created within a date range
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return List of workflow instances created within the date range
     */
    List<WorkflowInstance> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find workflow instances that were completed within a date range
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return List of workflow instances completed within the date range
     */
    List<WorkflowInstance> findByCompletedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Update the status of a workflow instance
     * @param id The ID of the workflow instance
     * @param status The new status
     * @param updatedAt The update timestamp
     * @return The number of updated records
     */
    @Modifying
    @Query("UPDATE WorkflowInstance wi SET wi.status = :status, wi.updatedAt = :updatedAt WHERE wi.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") WorkflowStatus status, @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * Check if an active workflow instance exists for the given entity
     * @param entityType The entity type
     * @param entityId The entity ID
     * @return true if an active workflow instance exists, false otherwise
     */
    @Query("""
        SELECT CASE WHEN COUNT(wi) > 0 THEN true ELSE false END 
        FROM WorkflowInstance wi 
        WHERE wi.entityType = :entityType 
        AND wi.entityId = :entityId 
        AND wi.status IN ('DRAFT', 'PENDING_APPROVAL')
    """)
    boolean existsActiveForEntity(@Param("entityType") String entityType, @Param("entityId") Long entityId);
    
    /**
     * Find workflow instances that are stuck in pending state for too long
     * @param olderThan The cutoff date
     * @return List of workflow instances that are stuck
     */
    @Query("""
        SELECT wi FROM WorkflowInstance wi 
        WHERE wi.status = 'PENDING_APPROVAL' 
        AND wi.updatedAt < :olderThan
    """)
    List<WorkflowInstance> findStuckWorkflows(@Param("olderThan") LocalDateTime olderThan);
}
