package com.capvest.repository.workflow;

import com.capvest.entity.workflow.WorkflowDefinition;
import com.capvest.entity.workflow.WorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {
    
    /**
     * Find all steps for a workflow definition
     * @param workflow The workflow definition
     * @return List of workflow steps ordered by step order
     */
    List<WorkflowStep> findByWorkflowOrderByStepOrder(WorkflowDefinition workflow);
    
    /**
     * Find a workflow step by workflow and step order
     * @param workflow The workflow definition
     * @param stepOrder The step order
     * @return Optional containing the workflow step if found
     */
    Optional<WorkflowStep> findByWorkflowAndStepOrder(WorkflowDefinition workflow, int stepOrder);
    
    /**
     * Find the first step in a workflow
     * @param workflow The workflow definition
     * @return Optional containing the first workflow step if found
     */
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow = :workflow AND ws.stepOrder = 1")
    Optional<WorkflowStep> findFirstStep(@Param("workflow") WorkflowDefinition workflow);
    
    /**
     * Find the next step in a workflow
     * @param workflow The workflow definition
     * @param currentStepOrder The current step order
     * @return Optional containing the next workflow step if found
     */
    @Query("""
        SELECT ws FROM WorkflowStep ws 
        WHERE ws.workflow = :workflow 
        AND ws.stepOrder > :currentStepOrder 
        ORDER BY ws.stepOrder ASC 
        LIMIT 1
    """)
    Optional<WorkflowStep> findNextStep(
        @Param("workflow") WorkflowDefinition workflow, 
        @Param("currentStepOrder") int currentStepOrder
    );
    
    /**
     * Find the previous step in a workflow
     * @param workflow The workflow definition
     * @param currentStepOrder The current step order
     * @return Optional containing the previous workflow step if found
     */
    @Query("""
        SELECT ws FROM WorkflowStep ws 
        WHERE ws.workflow = :workflow 
        AND ws.stepOrder < :currentStepOrder 
        ORDER BY ws.stepOrder DESC 
        LIMIT 1
    """)
    Optional<WorkflowStep> findPreviousStep(
        @Param("workflow") WorkflowDefinition workflow, 
        @Param("currentStepOrder") int currentStepOrder
    );
    
    /**
     * Find all steps that require approval for a workflow
     * @param workflow The workflow definition
     * @return List of workflow steps that require approval
     */
    List<WorkflowStep> findByWorkflowAndIsApprovalRequiredTrue(WorkflowDefinition workflow);
    
    /**
     * Count the number of steps in a workflow
     * @param workflow The workflow definition
     * @return The number of steps in the workflow
     */
    long countByWorkflow(WorkflowDefinition workflow);
    
    /**
     * Update the step order for steps after a certain point
     * @param workflow The workflow definition
     * @param fromOrder The order to start updating from
     * @param increment The amount to increment the order by
     * @return The number of updated records
     */
    @Modifying
    @Query("""
        UPDATE WorkflowStep ws 
        SET ws.stepOrder = ws.stepOrder + :increment 
        WHERE ws.workflow = :workflow 
        AND ws.stepOrder >= :fromOrder
    """)
    int updateStepOrdersAfter(
        @Param("workflow") WorkflowDefinition workflow, 
        @Param("fromOrder") int fromOrder, 
        @Param("increment") int increment
    );
    
    /**
     * Find all steps for a workflow definition with eager loading of approvers
     * @param workflow The workflow definition
     * @return List of workflow steps with approvers
     */
    @Query("""
        SELECT DISTINCT ws FROM WorkflowStep ws 
        LEFT JOIN FETCH ws.approvers 
        WHERE ws.workflow = :workflow 
        ORDER BY ws.stepOrder
    """)
    List<WorkflowStep> findByWorkflowWithApprovers(@Param("workflow") WorkflowDefinition workflow);
    
    /**
     * Check if a step with the given order already exists in the workflow
     * @param workflow The workflow definition
     * @param stepOrder The step order to check
     * @return true if a step with the order exists, false otherwise
     */
    boolean existsByWorkflowAndStepOrder(WorkflowDefinition workflow, int stepOrder);
    
    /**
     * Find the maximum step order in a workflow
     * @param workflow The workflow definition
     * @return The maximum step order, or 0 if no steps exist
     */
    @Query("SELECT COALESCE(MAX(ws.stepOrder), 0) FROM WorkflowStep ws WHERE ws.workflow = :workflow")
    int findMaxStepOrder(@Param("workflow") WorkflowDefinition workflow);
}
