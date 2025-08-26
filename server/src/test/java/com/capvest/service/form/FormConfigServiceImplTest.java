package com.capvest.service.form;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.dto.mapper.FormConfigMapper;
import com.capvest.entity.User;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import com.capvest.exception.ResourceAlreadyExistsException;
import com.capvest.exception.ResourceNotFoundException;
import com.capvest.repository.form.FormConfigRepository;
import com.capvest.repository.form.FormFieldRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

@ExtendWith(MockitoExtension.class)
class FormConfigServiceImplTest {

    @Mock
    private FormConfigRepository formConfigRepository;

    @Mock
    private FormFieldRepository formFieldRepository;

    @Mock
    private FormConfigMapper formConfigMapper;

    @InjectMocks
    private FormConfigServiceImpl formConfigService;

    private User testUser;
    private FormConfig formConfig;
    private FormConfigDTO formConfigDTO;
    private FormField formField;
    private FormFieldDTO formFieldDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        formField = new FormField();
        formField.setId(1L);
        formField.setFieldName("testField");
        formField.setFieldLabel("Test Field");
        formField.setFieldType("text");
        formField.setDataType("string");
        formField.setIsRequired(true);
        formField.setDisplayOrder(1);

        formFieldDTO = new FormFieldDTO();
        formFieldDTO.setId(1L);
        formFieldDTO.setFieldName("testField");
        formFieldDTO.setFieldLabel("Test Field");
        formFieldDTO.setFieldType("text");
        formFieldDTO.setDataType("string");
        formFieldDTO.setIsRequired(true);
        formFieldDTO.setDisplayOrder(1);

        formConfig = new FormConfig();
        formConfig.setId(1L);
        formConfig.setCode("TEST_FORM");
        formConfig.setName("Test Form");
        formConfig.setEntityType("com.example.Entity");
        formConfig.setFields(new ArrayList<>(List.of(formField)));

        formConfigDTO = new FormConfigDTO();
        formConfigDTO.setId(1L);
        formConfigDTO.setCode("TEST_FORM");
        formConfigDTO.setName("Test Form");
        formConfigDTO.setEntityType("com.example.Entity");
        formConfigDTO.setFields(List.of(formFieldDTO));
    }

    @Test
    void createFormConfig_ShouldCreateNewFormConfig() {
        // Arrange
        when(formConfigRepository.existsByEntityType(anyString())).thenReturn(false);
        when(formConfigRepository.findByCode(anyString())).thenReturn(Optional.empty());
        when(formConfigMapper.toEntity(any(FormConfigDTO.class))).return formConfig;
        when(formConfigRepository.save(any(FormConfig.class))).return formConfig;
        when(formConfigMapper.toDto(any(FormConfig.class))).return formConfigDTO;

        // Act
        FormConfigDTO result = formConfigService.createFormConfig(formConfigDTO, testUser);

        // Assert
        assertNotNull(result);
        assertEquals(formConfigDTO.getCode(), result.getCode());
        verify(formConfigRepository, times(1)).save(any(FormConfig.class));
    }

    @Test
    void createFormConfig_ShouldThrowWhenEntityTypeExists() {
        // Arrange
        when(formConfigRepository.existsByEntityType(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () ->
            formConfigService.createFormConfig(formConfigDTO, testUser)
        );
    }

    @Test
    void updateFormConfig_ShouldUpdateExistingFormConfig() {
        // Arrange
        when(formConfigRepository.findById(anyLong())).thenReturn(Optional.of(formConfig));
        when(formConfigRepository.existsByEntityTypeAndIdNot(anyString(), anyLong())).thenReturn(false);
        when(formConfigRepository.existsByCodeAndIdNot(anyString(), anyLong())).thenReturn(false);
        when(formConfigRepository.save(any(FormConfig.class))).return formConfig;
        when(formConfigMapper.toDto(any(FormConfig.class))).return formConfigDTO;

        // Act
        FormConfigDTO result = formConfigService.updateFormConfig(1L, formConfigDTO, testUser);

        // Assert
        assertNotNull(result);
        assertEquals(formConfigDTO.getCode(), result.getCode());
        verify(formConfigRepository, times(1)).save(any(FormConfig.class));
    }

    @Test
    void getFormConfigById_ShouldReturnFormConfig() {
        // Arrange
        when(formConfigRepository.findById(anyLong())).thenReturn(Optional.of(formConfig));
        when(formConfigMapper.toDto(any(FormConfig.class))).return formConfigDTO;

        // Act
        FormConfigDTO result = formConfigService.getFormConfigById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(formConfigDTO.getCode(), result.getCode());
    }

    @Test
    void getFormConfigById_ShouldThrowWhenNotFound() {
        // Arrange
        when(formConfigRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
            formConfigService.getFormConfigById(1L)
        );
    }

    @Test
    void getAllFormConfigs_ShouldReturnPageOfFormConfigs() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<FormConfig> page = new PageImpl<>(List.of(formConfig), pageable, 1);
        when(formConfigRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(formConfigMapper.toDto(any(FormConfig.class))).return formConfigDTO;

        // Act
        Page<FormConfigDTO> result = formConfigService.getAllFormConfigs(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(formConfigDTO.getCode(), result.getContent().get(0).getCode());
    }

    @Test
    void deleteFormConfig_ShouldDeleteExistingFormConfig() {
        // Arrange
        when(formConfigRepository.existsById(anyLong())).thenReturn(true);
        doNothing().when(formConfigRepository).deleteById(anyLong());

        // Act
        formConfigService.deleteFormConfig(1L, testUser);

        // Assert
        verify(formConfigRepository, times(1)).deleteById(1L);
    }

    @Test
    void addFormField_ShouldAddFieldToFormConfig() {
        // Arrange
        when(formConfigRepository.findById(anyLong())).thenReturn(Optional.of(formConfig));
        when(formFieldRepository.existsByFormConfigAndFieldName(any(FormConfig.class), anyString()))
            .thenReturn(false);
        when(formFieldRepository.save(any(FormField.class))).return formField;
        when(formConfigMapper.toFieldDto(any(FormField.class))).return formFieldDTO;

        // Act
        FormFieldDTO result = formConfigService.addFormField(1L, formFieldDTO, testUser);

        // Assert
        assertNotNull(result);
        assertEquals(formFieldDTO.getFieldName(), result.getFieldName());
        verify(formFieldRepository, times(1)).save(any(FormField.class));
    }

    @Test
    void updateFormField_ShouldUpdateExistingField() {
        // Arrange
        when(formFieldRepository.findById(anyLong())).thenReturn(Optional.of(formField));
        when(formFieldRepository.existsByFormConfigAndFieldNameAndIdNot(any(), anyString(), anyLong()))
            .thenReturn(false);
        when(formFieldRepository.save(any(FormField.class))).return formField;
        when(formConfigMapper.toFieldDto(any(FormField.class))).return formFieldDTO;

        // Act
        FormFieldDTO result = formConfigService.updateFormField(1L, formFieldDTO, testUser);

        // Assert
        assertNotNull(result);
        assertEquals(formFieldDTO.getFieldName(), result.getFieldName());
        verify(formFieldRepository, times(1)).save(any(FormField.class));
    }

    @Test
    void removeFormField_ShouldDeleteField() {
        // Arrange
        when(formFieldRepository.existsById(anyLong())).thenReturn(true);
        doNothing().when(formFieldRepository).deleteById(anyLong());

        // Act
        formConfigService.removeFormField(1L, testUser);

        // Assert
        verify(formFieldRepository, times(1)).deleteById(1L);
    }

    @Test
    void getFormFields_ShouldReturnFieldsForFormConfig() {
        // Arrange
        when(formConfigRepository.existsById(anyLong())).thenReturn(true);
        when(formFieldRepository.findByFormConfigOrderByDisplayOrderAsc(any(FormConfig.class)))
            .thenReturn(List.of(formField));
        when(formConfigMapper.toFieldDto(any(FormField.class))).return formFieldDTO;

        // Act
        List<FormFieldDTO> result = formConfigService.getFormFields(1L);

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(formFieldDTO.getFieldName(), result.get(0).getFieldName());
    }

    @Test
    void getFormFieldsByEntityType_ShouldReturnFieldsForEntityType() {
        // Arrange
        when(formConfigRepository.findByEntityType(anyString())).thenReturn(Optional.of(formConfig));
        when(formFieldRepository.findByFormConfigOrderByDisplayOrderAsc(any(FormConfig.class)))
            .thenReturn(List.of(formField));
        when(formConfigMapper.toFieldDto(any(FormField.class))).return formFieldDTO;

        // Act
        List<FormFieldDTO> result = formConfigService.getFormFieldsByEntityType("com.example.Entity");

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(formFieldDTO.getFieldName(), result.get(0).getFieldName());
    }

    @Test
    void existsByEntityType_ShouldReturnTrueWhenExists() {
        // Arrange
        when(formConfigRepository.existsByEntityType(anyString())).thenReturn(true);

        // Act
        boolean result = formConfigService.existsByEntityType("com.example.Entity");

        // Assert
        assertTrue(result);
    }
}
