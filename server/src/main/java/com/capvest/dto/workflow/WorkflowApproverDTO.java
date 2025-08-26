package com.capvest.dto.workflow;

import com.capvest.entity.workflow.ApproverStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * DTO for {@link com.capvest.entity.workflow.WorkflowApprover}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowApproverDTO extends BaseWorkflowDTO {

    @Schema(description = "ID of the workflow instance this approver is associated with")
    private Long workflowInstanceId;

    @Schema(description = "ID of the workflow step this approver is responsible for")
    private Long workflowStepId;

    @Schema(description = "Name of the workflow step this approver is responsible for")
    private String workflowStepName;

    @Schema(description = "ID of the user who is the approver")
    private Long userId;

    @Schema(description = "Username of the approver")
    private String username;

    @Schema(description = "Display name of the approver")
    private String displayName;

    @Schema(description = "Email of the approver")
    private String email;

    @Schema(description = "Status of the approval", 
            example = "PENDING",
            allowableValues = {"PENDING", "APPROVED", "REJECTED", "SKIPPED"})
    private ApproverStatus status = ApproverStatus.PENDING;

    @Schema(description = "Comments provided by the approver")
    private String comments;

    @Schema(description = "Date and time when the approval was submitted")
    private LocalDateTime actionDate;

    @Schema(description = "Whether the current user is this approver")
    private Boolean isCurrentUser = false;

    @Schema(description = "Whether this approver is required")
    private Boolean isRequired = true;

    @Schema(description = "The order of this approver in the approval sequence")
    private Integer approvalOrder;

    /**
     * Builder pattern for WorkflowApproverDTO.
     */
    public static class Builder {
        private final WorkflowApproverDTO dto = new WorkflowApproverDTO();

        public Builder id(Long id) {
            dto.setId(id);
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

        public Builder userId(Long userId) {
            dto.setUserId(userId);
            return this;
        }

        public Builder username(String username) {
            dto.setUsername(username);
            return this;
        }

        public Builder displayName(String displayName) {
            dto.setDisplayName(displayName);
            return this;
        }

        public Builder email(String email) {
            dto.setEmail(email);
            return this;
        }

        public Builder status(ApproverStatus status) {
            dto.setStatus(status);
            return this;
        }

        public Builder comments(String comments) {
            dto.setComments(comments);
            return this;
        }

        public Builder actionDate(LocalDateTime actionDate) {
            dto.setActionDate(actionDate);
            return this;
        }

        public Builder isCurrentUser(Boolean isCurrentUser) {
            dto.setIsCurrentUser(isCurrentUser);
            return this;
        }

        public Builder isRequired(Boolean isRequired) {
            dto.setIsRequired(isRequired);
            return this;
        }

        public Builder approvalOrder(Integer approvalOrder) {
            dto.setApprovalOrder(approvalOrder);
            return this;
        }

        public WorkflowApproverDTO build() {
            return dto;
        }
    }
}
