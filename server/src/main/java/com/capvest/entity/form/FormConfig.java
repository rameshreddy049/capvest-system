package com.capvest.entity.form;

import com.capvest.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity for form configuration
 */
@Entity
@Table(name = "cvs_form_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormConfig extends BaseEntity {
    
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_layout", columnDefinition = "jsonb")
    private Object defaultLayout;
    
    @OneToMany(mappedBy = "formConfig", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FormField> fields = new ArrayList<>();
    
    // Helper methods
    public void addField(FormField field) {
        fields.add(field);
        field.setFormConfig(this);
    }
    
    public void removeField(FormField field) {
        fields.remove(field);
        field.setFormConfig(null);
    }
}
