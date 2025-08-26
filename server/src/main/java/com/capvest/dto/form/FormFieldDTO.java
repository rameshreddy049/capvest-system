package com.capvest.dto.form;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for form field configuration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FormFieldDTO {
    private Long id;
    private String fieldName;
    private String fieldLabel;
    private String fieldType;
    private String dataType;
    private Boolean isRequired;
    private Boolean isUnique;
    private String defaultValue;
    private Map<String, Object> validationRules;
    private Integer displayOrder;
    private String groupName;
    private Boolean isActive;
    private Map<String, Object> metadata;
}
