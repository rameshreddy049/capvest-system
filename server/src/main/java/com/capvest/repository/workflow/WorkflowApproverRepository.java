package com.capvest.repository.workflow;

import com.capvest.entity.User;
import com.capvest.entity.workflow.WorkflowApprover;
import com.capvest.entity.workflow.WorkflowInstance;
import com.capvest.entity.workflow.WorkflowStep;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowApproverRepository extends JpaRepository<WorkflowApprover, Long> {

    /**
     * Find all approvers for a workflow instance
     * @param instance The workflow instance
     * @return List of workflow approvers
     */
    List<WorkflowApprover> findByInstance(WorkflowInstance instance);
    
    /**
     * Find all approvers for a specific workflow step
     * @param step The workflow step
     * @return List of workflow approvers for the step
     */
    List<WorkflowApprover> findByStep(WorkflowStep step);
    
    /**
     * Find all pending approvers for a workflow instance
     * @param instance The workflow instance
     * @return List of pending approvers
     */
    @Query("""
        SELECT wa FROM WorkflowApprover wa 
        WHERE wa.instance = :instance 
        AND wa.status = 'PENDING'
    """)
    List<WorkflowApprover> findPendingApprovers(@Param("instance") WorkflowInstance instance);
    
    /**
     * Find all approvers for a specific user
     * @param user The user
     * @return List of workflow approvers for the user
     */
    List<WorkflowApprover> findByUser(User user);
    
    /**
     * Find pending approvers for a specific user
     * @param user The user
     * @return List of pending workflow approvers for the user
     */
    @Query("""
        SELECT wa FROM WorkflowApprover wa 
        WHERE wa.user = :user 
        AND wa.status = 'PENDING'
    """)
    List<WorkflowApprover> findPendingByUser(@Param("user") User user);
    
    /**
     * Find a specific approver by instance, step, and user
     * @param instance The workflow instance
     * @param step The workflow step
     * @param user The user
     * @return Optional containing the workflow approver if found
     */
    Optional<WorkflowApprover> findByInstanceAndStepAndUser(
        WorkflowInstance instance, 
        WorkflowStep step, 
        User user
    );
    
    /**
     * Check if a user is an approver for a workflow instance
     * @param instance The workflow instance
     * @param user The user
     * @return true if the user is an approver, false otherwise
     */
    boolean existsByInstanceAndUser(WorkflowInstance instance, User user);
    
    /**
     * Count the number of pending approvers for a workflow step
     * @param step The workflow step
     * @return The count of pending approvers
     */
    @Query("""
        SELECT COUNT(wa) FROM WorkflowApprover wa 
        WHERE wa.step = :step 
        AND wa.status = 'PENDING'
    """)
    long countPendingApprovers(@Param("step") WorkflowStep step);
    
    /**
     * Count the number of approved approvers for a workflow step
     * @param step The workflow step
     * @return The count of approved approvers
     */
    @Query("""
        SELECT COUNT(wa) FROM WorkflowApprover wa 
        WHERE wa.step = :step 
        AND wa.status = 'APPROVED'
    """)
    long countApprovedApprovers(@Param("step") WorkflowStep step);
    
    /**
     * Update the status of a workflow approver
     * @param id The ID of the workflow approver
     * @param status The new status
     * @param comments Optional comments
     * @return The number of updated records
     */
    @Modifying
    @Query("""
        UPDATE WorkflowApprover wa 
        SET wa.status = :status, 
            wa.comments = :comments, 
            wa.actionDate = CURRENT_TIMESTAMP 
        WHERE wa.id = :id
    """)
    int updateStatus(
        @Param("id") Long id, 
        @Param("status") WorkflowApprover.ApprovalStatus status, 
        @Param("comments") String comments
    );
    
    /**
     * Find all approvers for a workflow instance with pagination
     * @param instance The workflow instance
     * @param pageable The pagination information
     * @return Page of workflow approvers
     */
    Page<WorkflowApprover> findByInstance(WorkflowInstance instance, Pageable pageable);
    
    /**
     * Find all approvers for a specific status
     * @param status The approval status
     * @return List of workflow approvers with the given status
     */
    List<WorkflowApprover> findByStatus(WorkflowApprover.ApprovalStatus status);
    
    /**
     * Find all approvers for a workflow instance and status
     * @param instance The workflow instance
     * @param status The approval status
     * @return List of matching workflow approvers
     */
    List<WorkflowApprover> findByInstanceAndStatus(
        WorkflowInstance instance, 
        WorkflowApprover.ApprovalStatus status
    );
    
    /**
     * Check if a user has already approved a workflow step
     * @param step The workflow step
     * @param user The user
     * @return true if the user has already approved the step, false otherwise
     */
    @Query("""
        SELECT CASE WHEN COUNT(wa) > 0 THEN true ELSE false END 
        FROM WorkflowApprover wa 
        WHERE wa.step = :step 
        AND wa.user = :user 
        AND wa.status = 'APPROVED'
    """)
    boolean hasUserApprovedStep(
        @Param("step") WorkflowStep step, 
        @Param("user") User user
    );
}
