package com.capvest.util;

import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.User;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Utility class for test data creation and common test operations
 */
public class TestUtils {

    /**
     * Creates a test user with the given username and role
     *
     * @param username The username
     * @param role    The role
     * @return A test user
     */
    public static User createTestUser(String username, String role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setActive(true);
        user.setRoles(role);
        return user;
    }

    /**
     * Creates a test form configuration
     *
     * @param code       The form code
     * @param entityType The entity type
     * @return A test form configuration
     */
    public static FormConfig createTestFormConfig(String code, String entityType) {
        FormConfig formConfig = new FormConfig();
        formConfig.setCode(code);
        formConfig.setName("Test Form - " + code);
        formConfig.setEntityType(entityType);
        formConfig.setDescription("Test form configuration for " + entityType);
        formConfig.setIsActive(true);
        return formConfig;
    }

    /**
     * Creates a test form field
     *
     * @param fieldName The field name
     * @param fieldType The field type
     * @param required  Whether the field is required
     * @param order     The display order
     * @return A test form field
     */
    public static FormField createTestFormField(String fieldName, String fieldType, boolean required, int order) {
        FormField field = new FormField();
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldName.replaceAll("([A-Z])", " $1").trim());
        field.setFieldType(fieldType);
        field.setDataType(getDataTypeFromFieldType(fieldType));
        field.setIsRequired(required);
        field.setDisplayOrder(order);
        field.setIsActive(true);
        return field;
    }

    /**
     * Creates a test form configuration DTO
     *
     * @param code       The form code
     * @param entityType The entity type
     * @return A test form configuration DTO
     */
    public static FormConfigDTO createTestFormConfigDTO(String code, String entityType) {
        FormConfigDTO dto = new FormConfigDTO();
        dto.setCode(code);
        dto.setName("Test Form - " + code);
        dto.setEntityType(entityType);
        dto.setDescription("Test form configuration for " + entityType);
        dto.setIsActive(true);
        return dto;
    }

    /**
     * Creates a test form field DTO
     *
     * @param fieldName The field name
     * @param fieldType The field type
     * @param required  Whether the field is required
     * @param order     The display order
     * @return A test form field DTO
     */
    public static FormFieldDTO createTestFormFieldDTO(String fieldName, String fieldType, boolean required, int order) {
        FormFieldDTO dto = new FormFieldDTO();
        dto.setFieldName(fieldName);
        dto.setFieldLabel(fieldName.replaceAll("([A-Z])", " $1").trim());
        dto.setFieldType(fieldType);
        dto.setDataType(getDataTypeFromFieldType(fieldType));
        dto.setIsRequired(required);
        dto.setDisplayOrder(order);
        dto.setIsActive(true);
        return dto;
    }

    /**
     * Helper method to determine data type from field type
     *
     * @param fieldType The field type
     * @return The corresponding data type
     */
    private static String getDataTypeFromFieldType(String fieldType) {
        switch (fieldType.toLowerCase()) {
            case "number":
            case "integer":
                return "integer";
            case "decimal":
            case "float":
                return "number";
            case "date":
                return "date";
            case "datetime":
                return "datetime";
            case "boolean":
            case "checkbox":
                return "boolean";
            case "select":
            case "multiselect":
            case "radio":
                return "string";
            default:
                return "string";
        }
    }

    /**
     * Generates a random string of the specified length
     *
     * @param length The length of the string to generate
     * @return A random string
     */
    public static String randomString(int length) {
        return UUID.randomUUID().toString().replaceAll("-", "").substring(0, Math.min(length, 32));
    }

    /**
     * Creates a list of test form fields
     *
     * @param count The number of fields to create
     * @return A list of test form fields
     */
    public static List<FormField> createTestFormFields(int count) {
        FormField[] fields = new FormField[count];
        for (int i = 0; i < count; i++) {
            fields[i] = createTestFormField("field" + (i + 1), "text", i % 2 == 0, i + 1);
        }
        return Arrays.asList(fields);
    }

    /**
     * Creates a list of test form field DTOs
     *
     * @param count The number of field DTOs to create
     * @return A list of test form field DTOs
     */
    public static List<FormFieldDTO> createTestFormFieldDTOs(int count) {
        FormFieldDTO[] dtos = new FormFieldDTO[count];
        for (int i = 0; i < count; i++) {
            dtos[i] = createTestFormFieldDTO("field" + (i + 1), "text", i % 2 == 0, i + 1);
        }
        return Arrays.asList(dtos);
    }
}
