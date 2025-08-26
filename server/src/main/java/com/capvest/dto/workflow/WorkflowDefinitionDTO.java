package com.capvest.dto.workflow;

import com.capvest.entity.workflow.WorkflowStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for {@link com.capvest.entity.workflow.WorkflowDefinition}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowDefinitionDTO extends BaseWorkflowDTO {
    
    @Schema(description = "Name of the workflow definition", example = "Expense Approval Workflow")
    private String name;
    
    @Schema(description = "Description of the workflow definition", 
            example = "Workflow for approving employee expenses")
    private String description;
    
    @Schema(description = "Type of entity this workflow applies to", 
            example = "EXPENSE_REPORT", 
            allowableValues = {"USER", "ROLE", "EXPENSE_REPORT", "PURCHASE_ORDER"})
    private String entityType;
    
    @Schema(description = "Whether approval is required for this workflow", example = "true")
    private boolean requiresApproval = true;
    
    @Schema(description = "Minimum number of approvals required", example = "1")
    private int minApprovals = 1;
    
    @Schema(description = "Current status of the workflow definition", 
            example = "ACTIVE", 
            allowableValues = {"DRAFT", "ACTIVE", "INACTIVE"})
    private WorkflowStatus status;
    
    @Schema(description = "Username of the user who created this workflow definition")
    private String createdBy;
    
    @Schema(description = "List of steps in this workflow definition")
    private List<WorkflowStepDTO> steps = new ArrayList<>();
    
    @Schema(description = "Whether this workflow definition is active")
    @Override
    public boolean isActive() {
        return status == WorkflowStatus.ACTIVE;
    }
    
    /**
     * Builder pattern for WorkflowDefinitionDTO.
     */
    public static class Builder {
        private final WorkflowDefinitionDTO dto = new WorkflowDefinitionDTO();
        
        public Builder id(Long id) {
            dto.setId(id);
            return this;
        }
        
        public Builder name(String name) {
            dto.setName(name);
            return this;
        }
        
        public Builder description(String description) {
            dto.setDescription(description);
            return this;
        }
        
        public Builder entityType(String entityType) {
            dto.setEntityType(entityType);
            return this;
        }
        
        public Builder requiresApproval(boolean requiresApproval) {
            dto.setRequiresApproval(requiresApproval);
            return this;
        }
        
        public Builder minApprovals(int minApprovals) {
            dto.setMinApprovals(minApprovals);
            return this;
        }
        
        public Builder status(WorkflowStatus status) {
            dto.setStatus(status);
            return this;
        }
        
        public Builder createdBy(String createdBy) {
            dto.setCreatedBy(createdBy);
            return this;
        }
        
        public Builder step(WorkflowStepDTO step) {
            dto.getSteps().add(step);
            return this;
        }
        
        public Builder steps(List<WorkflowStepDTO> steps) {
            dto.setSteps(steps);
            return this;
        }
        
        public WorkflowDefinitionDTO build() {
            return dto;
        }
    }
}
