package com.capvest.entity.form;

import com.capvest.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

/**
 * Entity for form field configuration
 */
@Entity
@Table(name = "cvs_form_fields")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormField extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_config_id", nullable = false)
    private FormConfig formConfig;
    
    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName;
    
    @Column(name = "field_label", nullable = false, length = 100)
    private String fieldLabel;
    
    @Column(name = "field_type", nullable = false, length = 50)
    private String fieldType;
    
    @Column(name = "data_type", nullable = false, length = 50)
    private String dataType;
    
    @Column(name = "is_required")
    private Boolean isRequired;
    
    @Column(name = "is_unique")
    private Boolean isUnique;
    
    @Column(name = "default_value", length = 500)
    private String defaultValue;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> validationRules = new HashMap<>();
    
    @Column(name = "display_order")
    private Integer displayOrder;
    
    @Column(name = "group_name", length = 100)
    private String groupName;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
    
    // Helper method to add a validation rule
    public void addValidationRule(String key, Object value) {
        if (validationRules == null) {
            validationRules = new HashMap<>();
        }
        validationRules.put(key, value);
    }
    
    // Helper method to remove a validation rule
    public void removeValidationRule(String key) {
        if (validationRules != null) {
            validationRules.remove(key);
        }
    }
}
