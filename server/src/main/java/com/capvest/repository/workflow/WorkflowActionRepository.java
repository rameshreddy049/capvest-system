package com.capvest.repository.workflow;

import com.capvest.entity.workflow.WorkflowAction;
import com.capvest.entity.workflow.WorkflowAction.ActionType;
import com.capvest.entity.workflow.WorkflowInstance;
import com.capvest.entity.workflow.WorkflowStep;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WorkflowActionRepository extends JpaRepository<WorkflowAction, Long> {

    /**
     * Find all actions for a workflow instance
     * @param instance The workflow instance
     * @return List of actions ordered by creation date (newest first)
     */
    List<WorkflowAction> findByInstanceOrderByActionDateDesc(WorkflowInstance instance);

    /**
     * Find all actions for a workflow instance with pagination
     * @param instance The workflow instance
     * @param pageable The pagination information
     * @return Page of actions ordered by creation date (newest first)
     */
    Page<WorkflowAction> findByInstanceOrderByActionDateDesc(WorkflowInstance instance, Pageable pageable);

    /**
     * Find all actions of a specific type for a workflow instance
     * @param instance The workflow instance
     * @param actionType The action type
     * @return List of matching actions ordered by creation date (newest first)
     */
    List<WorkflowAction> findByInstanceAndActionTypeOrderByActionDateDesc(
        WorkflowInstance instance, 
        ActionType actionType
    );

    /**
     * Find all actions performed by a specific user
     * @param performedBy The user who performed the actions
     * @return List of actions performed by the user
     */
    List<WorkflowAction> findByPerformedByOrderByActionDateDesc(User performedBy);

    /**
     * Find all actions performed within a date range
     * @param startDate The start date (inclusive)
     * @param endDate The end date (inclusive)
     * @return List of actions performed within the date range
     */
    List<WorkflowAction> findByActionDateBetween(
        LocalDateTime startDate, 
        LocalDateTime endDate
    );

    /**
     * Check if an approval action exists for a specific step
     * @param step The workflow step
     * @return true if an approval action exists, false otherwise
     */
    boolean existsByStepAndActionType(WorkflowStep step, ActionType actionType);

    /**
     * Find the most recent action for a workflow instance
     * @param instance The workflow instance
     * @return The most recent action, or empty if no actions exist
     */
    @Query("""
        SELECT wa FROM WorkflowAction wa 
        WHERE wa.instance = :instance 
        ORDER BY wa.actionDate DESC 
        LIMIT 1
    """)
    Optional<WorkflowAction> findLatestAction(@Param("instance") WorkflowInstance instance);

    /**
     * Find all approval actions for a workflow instance
     * @param instance The workflow instance
     * @return List of approval actions
     */
    @Query("""
        SELECT wa FROM WorkflowAction wa 
        WHERE wa.instance = :instance 
        AND wa.actionType = 'APPROVE'
        ORDER BY wa.actionDate DESC
    """)
    List<WorkflowAction> findApprovalActions(@Param("instance") WorkflowInstance instance);

    /**
     * Count actions by type for a workflow instance
     * @param instance The workflow instance
     * @param actionType The action type
     * @return The count of matching actions
     */
    long countByInstanceAndActionType(WorkflowInstance instance, ActionType actionType);

    /**
     * Find all actions for a workflow step
     * @param step The workflow step
     * @return List of actions for the step
     */
    List<WorkflowAction> findByStepOrderByActionDateDesc(WorkflowStep step);

    /**
     * Find actions by multiple criteria
     * @param instance The workflow instance (optional)
     * @param actionType The action type (optional)
     * @param startDate The start date (optional)
     * @param endDate The end date (optional)
     * @return List of matching actions
     */
    @Query("""
        SELECT wa FROM WorkflowAction wa 
        WHERE (:instance IS NULL OR wa.instance = :instance)
        AND (:actionType IS NULL OR wa.actionType = :actionType)
        AND (:startDate IS NULL OR wa.actionDate >= :startDate)
        AND (:endDate IS NULL OR wa.actionDate <= :endDate)
        ORDER BY wa.actionDate DESC
    """)
    List<WorkflowAction> findByCriteria(
        @Param("instance") WorkflowInstance instance,
        @Param("actionType") ActionType actionType,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find the last approval action for a workflow step
     * @param step The workflow step
     * @return The last approval action, or empty if none exists
     */
    @Query("""
        SELECT wa FROM WorkflowAction wa 
        WHERE wa.step = :step 
        AND wa.actionType = 'APPROVE'
        ORDER BY wa.actionDate DESC 
        LIMIT 1
    """)
    Optional<WorkflowAction> findLastApprovalForStep(@Param("step") WorkflowStep step);
}
