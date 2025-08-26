package com.capvest.dto.workflow;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for {@link com.capvest.entity.workflow.WorkflowStep}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowStepDTO extends BaseWorkflowDTO {

    @Schema(description = "Name of the workflow step", example = "Manager Approval")
    private String name;

    @Schema(description = "Description of the workflow step", 
            example = "Requires approval from the department manager")
    private String description;

    @Schema(description = "Order of this step in the workflow", example = "1")
    private int stepOrder;

    @Schema(description = "ID of the role that can approve this step")
    private Long roleId;

    @Schema(description = "Name of the role that can approve this step")
    private String roleName;

    @Schema(description = "Whether this step requires all approvers to approve", example = "true")
    private boolean requireAllApprovers = true;

    @Schema(description = "Whether this step requires a comment when approving/rejecting", example = "true")
    private boolean requireComment = false;

    @Schema(description = "Whether this step is the final approval step", example = "false")
    private boolean isFinalStep = false;

    @Schema(description = "Whether this step is active")
    private boolean active = true;

    @Schema(description = "List of approvers for this step")
    private List<WorkflowApproverDTO> approvers = new ArrayList<>();

    @Schema(description = "ID of the workflow definition this step belongs to")
    private Long workflowDefinitionId;

    @Schema(description = "Name of the workflow definition this step belongs to")
    private String workflowName;

    /**
     * Builder pattern for WorkflowStepDTO.
     */
    public static class Builder {
        private final WorkflowStepDTO dto = new WorkflowStepDTO();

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

        public Builder stepOrder(int stepOrder) {
            dto.setStepOrder(stepOrder);
            return this;
        }

        public Builder roleId(Long roleId) {
            dto.setRoleId(roleId);
            return this;
        }

        public Builder roleName(String roleName) {
            dto.setRoleName(roleName);
            return this;
        }

        public Builder requireAllApprovers(boolean requireAllApprovers) {
            dto.setRequireAllApprovers(requireAllApprovers);
            return this;
        }

        public Builder requireComment(boolean requireComment) {
            dto.setRequireComment(requireComment);
            return this;
        }

        public Builder isFinalStep(boolean isFinalStep) {
            dto.setFinalStep(isFinalStep);
            return this;
        }

        public Builder active(boolean active) {
            dto.setActive(active);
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

        public Builder approver(WorkflowApproverDTO approver) {
            dto.getApprovers().add(approver);
            return this;
        }

        public Builder approvers(List<WorkflowApproverDTO> approvers) {
            dto.setApprovers(approvers);
            return this;
        }

        public WorkflowStepDTO build() {
            return dto;
        }
    }
}
