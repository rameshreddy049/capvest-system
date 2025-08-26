package com.capvest.controller.form;

import com.capvest.dto.ApiResponse;
import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.User;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import com.capvest.repository.form.FormConfigRepository;
import com.capvest.repository.form.FormFieldRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FormConfigControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FormConfigRepository formConfigRepository;

    @Autowired
    private FormFieldRepository formFieldRepository;

    private FormConfig testFormConfig;
    private FormField testFormField;
    private final String baseUrl = "/api/v1/forms/configs";

    @BeforeEach
    void setUp() {
        // Clear any existing data
        formFieldRepository.deleteAll();
        formConfigRepository.deleteAll();

        // Create a test form config
        testFormConfig = new FormConfig();
        testFormConfig.setCode("TEST_FORM_" + UUID.randomUUID().toString().substring(0, 8));
        testFormConfig.setName("Test Form");
        testFormConfig.setEntityType("com.example.Entity");
        testFormConfig.setDescription("Test form configuration");
        testFormConfig = formConfigRepository.save(testFormConfig);

        // Create a test form field
        testFormField = new FormField();
        testFormField.setFieldName("testField");
        testFormField.setFieldLabel("Test Field");
        testFormField.setFieldType("text");
        testFormField.setDataType("string");
        testFormField.setIsRequired(true);
        testFormField.setDisplayOrder(1);
        testFormField.setFormConfig(testFormConfig);
        testFormField = formFieldRepository.save(testFormField);

        // Update the form config with the field
        testFormConfig.setFields(List.of(testFormField));
        testFormConfig = formConfigRepository.save(testFormConfig);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void createFormConfig_ShouldReturnCreated() throws Exception {
        // Arrange
        FormConfigDTO newFormConfig = new FormConfigDTO();
        newFormConfig.setCode("NEW_FORM_" + UUID.randomUUID().toString().substring(0, 8));
        newFormConfig.setName("New Test Form");
        newFormConfig.setEntityType("com.example.NewEntity");
        newFormConfig.setDescription("New test form configuration");

        // Act & Assert
        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newFormConfig)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value(newFormConfig.getCode()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void getFormConfigById_ShouldReturnFormConfig() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/" + testFormConfig.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(testFormConfig.getId()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void updateFormConfig_ShouldUpdateAndReturnUpdatedFormConfig() throws Exception {
        // Arrange
        String updatedName = "Updated Test Form";
        testFormConfig.setName(updatedName);
        FormConfigDTO updatedFormConfig = mapToDto(testFormConfig);

        // Act & Assert
        mockMvc.perform(put(baseUrl + "/" + testFormConfig.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedFormConfig)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value(updatedName));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void deleteFormConfig_ShouldReturnNoContent() throws Exception {
        // Act & Assert
        mockMvc.perform(delete(baseUrl + "/" + testFormConfig.getId()))
                .andExpect(status().isNoContent());

        // Verify deletion
        assertFalse(formConfigRepository.existsById(testFormConfig.getId()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void addFormField_ShouldAddFieldToFormConfig() throws Exception {
        // Arrange
        FormFieldDTO newField = new FormFieldDTO();
        newField.setFieldName("newField");
        newField.setFieldLabel("New Field");
        newField.setFieldType("number");
        newField.setDataType("integer");
        newField.setIsRequired(false);
        newField.setDisplayOrder(2);

        // Act & Assert
        mockMvc.perform(post(baseUrl + "/" + testFormConfig.getId() + "/fields")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newField)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fieldName").value(newField.getFieldName()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void updateFormField_ShouldUpdateField() throws Exception {
        // Arrange
        String updatedLabel = "Updated Field Label";
        testFormField.setFieldLabel(updatedLabel);
        FormFieldDTO updatedField = mapToFieldDto(testFormField);

        // Act & Assert
        mockMvc.perform(put(baseUrl + "/fields/" + testFormField.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedField)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fieldLabel").value(updatedLabel));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void removeFormField_ShouldRemoveField() throws Exception {
        // Act & Assert
        mockMvc.perform(delete(baseUrl + "/fields/" + testFormField.getId()))
                .andExpect(status().isNoContent());

        // Verify deletion
        assertFalse(formFieldRepository.existsById(testFormField.getId()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getFormFields_ShouldReturnFieldsForFormConfig() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/" + testFormConfig.getId() + "/fields"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].fieldName").value(testFormField.getFieldName()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getFormConfigByEntityType_ShouldReturnFormConfig() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/entity-type/" + testFormConfig.getEntityType()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.entityType").value(testFormConfig.getEntityType()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getFormFieldsByEntityType_ShouldReturnFields() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/entity-type/" + testFormConfig.getEntityType() + "/fields"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].fieldName").value(testFormField.getFieldName()));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void existsByEntityType_ShouldReturnTrueWhenExists() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/exists/entity-type/" + testFormConfig.getEntityType()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void existsByEntityType_ShouldReturnFalseWhenNotExists() throws Exception {
        // Act & Assert
        mockMvc.perform(get(baseUrl + "/exists/entity-type/nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(false));
    }

    // Helper methods
    private FormConfigDTO mapToDto(FormConfig formConfig) {
        FormConfigDTO dto = new FormConfigDTO();
        dto.setId(formConfig.getId());
        dto.setCode(formConfig.getCode());
        dto.setName(formConfig.getName());
        dto.setDescription(formConfig.getDescription());
        dto.setEntityType(formConfig.getEntityType());
        dto.setDefaultLayout(formConfig.getDefaultLayout());
        dto.setIsActive(formConfig.getIsActive());
        return dto;
    }

    private FormFieldDTO mapToFieldDto(FormField formField) {
        FormFieldDTO dto = new FormFieldDTO();
        dto.setId(formField.getId());
        dto.setFieldName(formField.getFieldName());
        dto.setFieldLabel(formField.getFieldLabel());
        dto.setFieldType(formField.getFieldType());
        dto.setDataType(formField.getDataType());
        dto.setIsRequired(formField.getIsRequired());
        dto.setIsUnique(formField.getIsUnique());
        dto.setDefaultValue(formField.getDefaultValue());
        dto.setValidationRules(formField.getValidationRules());
        dto.setDisplayOrder(formField.getDisplayOrder());
        dto.setGroupName(formField.getGroupName());
        dto.setMetadata(formField.getMetadata());
        dto.setIsActive(formField.getIsActive());
        return dto;
    }
}
