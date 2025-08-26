package com.capvest.dto.mapper;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper for converting between FormConfig/FormField entities and DTOs
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FormConfigMapper {

    FormConfigMapper INSTANCE = Mappers.getMapper(FormConfigMapper.class);

    /**
     * Convert FormConfig entity to FormConfigDTO
     * @param formConfig The FormConfig entity
     * @return The FormConfigDTO
     */
    @Mapping(target = "fields", source = "fields")
    FormConfigDTO toDto(FormConfig formConfig);

    /**
     * Convert FormConfigDTO to FormConfig entity
     * @param formConfigDTO The FormConfigDTO
     * @return The FormConfig entity
     */
    @Mapping(target = "fields", ignore = true) // Will be handled separately
    FormConfig toEntity(FormConfigDTO formConfigDTO);

    /**
     * Update FormConfig entity from FormConfigDTO
     * @param formConfigDTO The FormConfigDTO with updated values
     * @param formConfig The FormConfig entity to update
     */
    @Mapping(target = "fields", ignore = true) // Will be handled separately
    void updateEntity(FormConfigDTO formConfigDTO, @MappingTarget FormConfig formConfig);

    /**
     * Convert FormField entity to FormFieldDTO
     * @param formField The FormField entity
     * @return The FormFieldDTO
     */
    FormFieldDTO toFieldDto(FormField formField);

    /**
     * Convert FormFieldDTO to FormField entity
     * @param formFieldDTO The FormFieldDTO
     * @return The FormField entity
     */
    FormField toFieldEntity(FormFieldDTO formFieldDTO);

    /**
     * Update FormField entity from FormFieldDTO
     * @param formFieldDTO The FormFieldDTO with updated values
     * @param formField The FormField entity to update
     */
    void updateFieldEntity(FormFieldDTO formFieldDTO, @MappingTarget FormField formField);

    /**
     * Convert list of FormField entities to list of FormFieldDTOs
     * @param formFields List of FormField entities
     * @return List of FormFieldDTOs
     */
    List<FormFieldDTO> toFieldDtos(List<FormField> formFields);

    /**
     * Convert list of FormFieldDTOs to list of FormField entities
     * @param formFieldDTOs List of FormFieldDTOs
     * @return List of FormField entities
     */
    List<FormField> toFieldEntities(List<FormFieldDTO> formFieldDTOs);
}
