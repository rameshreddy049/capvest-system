package com.capvest.dto.workflow;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Base DTO class for workflow-related DTOs with common fields.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class BaseWorkflowDTO {
    protected Long id;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;
    protected LocalDateTime deletedAt;
    protected boolean active;
}
