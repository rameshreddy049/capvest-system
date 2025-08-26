package com.capvest.dto.workflow;

import com.capvest.entity.workflow.WorkflowActionType;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * DTO for {@link com.capvest.entity.workflow.WorkflowAction}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowActionDTO extends BaseWorkflowDTO {

    @Schema(description = "Type of action performed", 
            example = "APPROVED",
            allowableValues = {"SUBMITTED", "APPROVED", "REJECTED", "RETURNED", "CANCELLED", "COMMENTED"})
    private WorkflowActionType actionType;

    @Schema(description = "Comments or notes for the action")
    private String comments;

    @Schema(description = "Username of the user who performed the action")
    private String performedBy;

    @Schema(description = "ID of the workflow instance this action belongs to")
    private Long workflowInstanceId;

    @Schema(description = "ID of the workflow step this action was performed on")
    private Long workflowStepId;

    @Schema(description = "Name of the workflow step this action was performed on")
    private String workflowStepName;

    @Schema(description = "Date and time when the action was performed")
    private LocalDateTime performedAt;

    /**
     * Builder pattern for WorkflowActionDTO.
     */
    public static class Builder {
        private final WorkflowActionDTO dto = new WorkflowActionDTO();

        public Builder id(Long id) {
            dto.setId(id);
            return this;
        }

        public Builder actionType(WorkflowActionType actionType) {
            dto.setActionType(actionType);
            return this;
        }

        public Builder comments(String comments) {
            dto.setComments(comments);
            return this;
        }

        public Builder performedBy(String performedBy) {
            dto.setPerformedBy(performedBy);
            return this;
        }

        public Builder workflowInstanceId(Long workflowInstanceId) {
            dto.setWorkflowInstanceId(workflowInstanceId);
            return this;
        }

        public Builder workflowStepId(Long workflowStepId) {
            dto.setWorkflowStepId(workflowStepId);
            return this;
        }

        public Builder workflowStepName(String workflowStepName) {
            dto.setWorkflowStepName(workflowStepName);
            return this;
        }

        public Builder performedAt(LocalDateTime performedAt) {
            dto.setPerformedAt(performedAt);
            return this;
        }

        public WorkflowActionDTO build() {
            return dto;
        }
    }
}
