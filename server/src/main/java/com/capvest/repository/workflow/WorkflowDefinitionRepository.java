package com.capvest.repository.workflow;

import com.capvest.entity.workflow.WorkflowDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, Long> {
    
    /**
     * Find workflow definition by entity type
     * @param entityType The entity type to search for
     * @return Optional containing the workflow definition if found
     */
    Optional<WorkflowDefinition> findByEntityType(String entityType);
    
    /**
     * Find all active workflow definitions
     * @return List of active workflow definitions
     */
    @Query("SELECT wd FROM WorkflowDefinition wd WHERE wd.isActive = true AND wd.deletedAt IS NULL")
    List<WorkflowDefinition> findAllActive();
    
    /**
     * Check if a workflow definition exists for the given entity type
     * @param entityType The entity type to check
     * @return true if a workflow definition exists, false otherwise
     */
    boolean existsByEntityType(String entityType);
    
    /**
     * Find workflow definitions by name (case-insensitive)
     * @param name The name to search for
     * @return List of matching workflow definitions
     */
    List<WorkflowDefinition> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find workflow definitions that require approval
     * @param requiresApproval Whether to find workflows that require approval
     * @return List of matching workflow definitions
     */
    List<WorkflowDefinition> findByRequiresApproval(boolean requiresApproval);
    
    /**
     * Count workflow definitions by entity type
     * @param entityType The entity type to count
     * @return The count of workflow definitions for the entity type
     */
    long countByEntityType(String entityType);
    
    /**
     * Find workflow definitions by entity type and active status
     * @param entityType The entity type to search for
     * @param isActive Whether the workflow should be active
     * @return List of matching workflow definitions
     */
    List<WorkflowDefinition> findByEntityTypeAndIsActive(String entityType, boolean isActive);
    
    /**
     * Check if a workflow definition with the given name already exists (case-insensitive)
     * @param name The name to check
     * @return true if a workflow definition with the name exists, false otherwise
     */
    @Query("SELECT COUNT(wd) > 0 FROM WorkflowDefinition wd WHERE LOWER(wd.name) = LOWER(:name)")
    boolean existsByNameIgnoreCase(@Param("name") String name);
    
    /**
     * Find workflow definitions that are marked for deletion
     * @return List of workflow definitions marked for deletion
     */
    @Query("SELECT wd FROM WorkflowDefinition wd WHERE wd.deletedAt IS NOT NULL")
    List<WorkflowDefinition> findDeleted();
}
