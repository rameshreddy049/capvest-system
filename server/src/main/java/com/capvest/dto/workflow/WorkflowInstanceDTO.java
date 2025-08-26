package com.capvest.dto.workflow;

import com.capvest.entity.workflow.WorkflowStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for {@link com.capvest.entity.workflow.WorkflowInstance}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowInstanceDTO extends BaseWorkflowDTO {

    @Schema(description = "ID of the workflow definition this instance is based on")
    private Long workflowDefinitionId;

    @Schema(description = "Name of the workflow definition")
    private String workflowName;

    @Schema(description = "Type of entity this workflow instance is for", 
            example = "EXPENSE_REPORT")
    private String entityType;

    @Schema(description = "ID of the entity this workflow instance is for")
    private Long entityId;

    @Schema(description = "Current status of the workflow instance", 
            example = "PENDING_APPROVAL",
            allowableValues = {"DRAFT", "PENDING_APPROVAL", "APPROVED", "REJECTED", "CANCELLED", "COMPLETED"})
    private WorkflowStatus status;

    @Schema(description = "ID of the current step in the workflow")
    private Long currentStepId;

    @Schema(description = "Name of the current step in the workflow")
    private String currentStepName;

    @Schema(description = "Username of the user who created this workflow instance")
    private String createdBy;

    @Schema(description = "Date and time when the workflow was completed")
    private LocalDateTime completedAt;

    @Schema(description = "Comments for the workflow instance")
    private String comments;

    @ArraySchema(schema = @Schema(implementation = WorkflowActionDTO.class))
    private List<WorkflowActionDTO> actions = new ArrayList<>();

    @ArraySchema(schema = @Schema(implementation = WorkflowApproverDTO.class))
    private List<WorkflowApproverDTO> approvers = new ArrayList<>();

    @Schema(description = "Whether the current user can approve this workflow instance")
    private Boolean canApprove = false;

    @Schema(description = "Whether the current user can edit this workflow instance")
    private Boolean canEdit = false;

    @Schema(description = "Whether the workflow instance is in a terminal state")
    public boolean isTerminal() {
        return status == WorkflowStatus.APPROVED || 
               status == WorkflowStatus.REJECTED || 
               status == WorkflowStatus.CANCELLED || 
               status == WorkflowStatus.COMPLETED;
    }

    /**
     * Builder pattern for WorkflowInstanceDTO.
     */
    public static class Builder {
        private final WorkflowInstanceDTO dto = new WorkflowInstanceDTO();

        public Builder id(Long id) {
            dto.setId(id);
            return this;
        }

        public Builder workflowDefinitionId(Long workflowDefinitionId) {
            dto.setWorkflowDefinitionId(workflowDefinitionId);
            return this;
        }

        public Builder workflowName(String workflowName) {
            dto.setWorkflowName(workflowName);
            return this;
        }

        public Builder entityType(String entityType) {
            dto.setEntityType(entityType);
            return this;
        }

        public Builder entityId(Long entityId) {
            dto.setEntityId(entityId);
            return this;
        }

        public Builder status(WorkflowStatus status) {
            dto.setStatus(status);
            return this;
        }

        public Builder currentStepId(Long currentStepId) {
            dto.setCurrentStepId(currentStepId);
            return this;
        }

        public Builder currentStepName(String currentStepName) {
            dto.setCurrentStepName(currentStepName);
            return this;
        }

        public Builder createdBy(String createdBy) {
            dto.setCreatedBy(createdBy);
            return this;
        }

        public Builder completedAt(LocalDateTime completedAt) {
            dto.setCompletedAt(completedAt);
            return this;
        }

        public Builder comments(String comments) {
            dto.setComments(comments);
            return this;
        }

        public Builder action(WorkflowActionDTO action) {
            dto.getActions().add(action);
            return this;
        }

        public Builder actions(List<WorkflowActionDTO> actions) {
            dto.setActions(actions);
            return this;
        }

        public Builder approver(WorkflowApproverDTO approver) {
            dto.getApprovers().add(approver);
            return this;
        }

        public Builder approvers(List<WorkflowApproverDTO> approvers) {
            dto.setApprovers(approvers);
            return this;
        }

        public Builder canApprove(Boolean canApprove) {
            dto.setCanApprove(canApprove);
            return this;
        }

        public Builder canEdit(Boolean canEdit) {
            dto.setCanEdit(canEdit);
            return this;
        }

        public WorkflowInstanceDTO build() {
            return dto;
        }
    }
}
