package com.capvest.dto.mapper;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the FormConfigMapper interface
 */
@Mapper(componentModel = "spring")
public abstract class FormConfigMapperImpl implements FormConfigMapper {

    @Override
    @Mapping(target = "fields", source = "fields")
    public abstract FormConfigDTO toDto(FormConfig formConfig);

    @Override
    @Mapping(target = "fields", ignore = true)
    public abstract FormConfig toEntity(FormConfigDTO formConfigDTO);

    @Override
    @Mapping(target = "formConfig", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    public abstract FormField toFieldEntity(FormFieldDTO formFieldDTO);

    @Override
    public abstract FormFieldDTO toFieldDto(FormField formField);

    @Override
    public List<FormFieldDTO> toFieldDtos(List<FormField> formFields) {
        if (formFields == null) {
            return null;
        }
        return formFields.stream()
            .map(this::toFieldDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<FormField> toFieldEntities(List<FormFieldDTO> formFieldDTOs) {
        if (formFieldDTOs == null) {
            return null;
        }
        return formFieldDTOs.stream()
            .map(this::toFieldEntity)
            .collect(Collectors.toList());
    }

    @AfterMapping
    protected void afterToEntity(FormConfigDTO dto, @MappingTarget FormConfig entity) {
        // Handle the fields after the main mapping
        if (dto.getFields() != null) {
            List<FormField> fields = toFieldEntities(dto.getFields());
            fields.forEach(field -> field.setFormConfig(entity));
            entity.setFields(fields);
        }
    }

    @AfterMapping
    protected void afterToDto(FormConfig entity, @MappingTarget FormConfigDTO dto) {
        // Handle the fields after the main mapping
        if (entity.getFields() != null) {
            List<FormFieldDTO> fieldDTOs = toFieldDtos(entity.getFields());
            dto.setFields(fieldDTOs);
        }
    }
}
