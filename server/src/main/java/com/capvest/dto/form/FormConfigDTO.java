package com.capvest.dto.form;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for form configuration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FormConfigDTO {
    private Long id;
    private String code;
    private String name;
    private String description;
    private String entityType;
    private Boolean isActive;
    private Object defaultLayout; // JSON structure for UI layout
    private List<FormFieldDTO> fields;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
