package com.capvest.controller.form;

import com.capvest.dto.ApiResponse;
import com.capvest.dto.form.FormConfigDTO;
import com.capvest.dto.form.FormFieldDTO;
import com.capvest.entity.User;
import com.capvest.service.form.FormConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST controller for managing form configurations
 */
@RestController
@RequestMapping("/api/v1/forms/configs")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Form Configuration", description = "APIs for managing form configurations and fields")
public class FormConfigController {

    private final FormConfigService formConfigService;

    @PostMapping
    @Operation(summary = "Create a new form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Form configuration created successfully",
            content = @Content(schema = @Schema(implementation = FormConfigDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Form configuration already exists")
    })
    public ResponseEntity<ApiResponse<FormConfigDTO>> createFormConfig(
            @Valid @RequestBody FormConfigDTO formConfigDTO,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Creating new form configuration: {}", formConfigDTO.getName());
        FormConfigDTO createdConfig = formConfigService.createFormConfig(formConfigDTO, currentUser);
        
        return ResponseEntity
            .created(URI.create("/api/v1/forms/configs/" + createdConfig.getId()))
            .body(ApiResponse.success(createdConfig, "Form configuration created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Form configuration updated successfully",
            content = @Content(schema = @Schema(implementation = FormConfigDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found")
    })
    public ResponseEntity<ApiResponse<FormConfigDTO>> updateFormConfig(
            @PathVariable Long id,
            @Valid @RequestBody FormConfigDTO formConfigDTO,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Updating form configuration with ID: {}", id);
        FormConfigDTO updatedConfig = formConfigService.updateFormConfig(id, formConfigDTO, currentUser);
        
        return ResponseEntity
            .ok(ApiResponse.success(updatedConfig, "Form configuration updated successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a form configuration by ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Form configuration found",
            content = @Content(schema = @Schema(implementation = FormConfigDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found")
    })
    public ResponseEntity<ApiResponse<FormConfigDTO>> getFormConfigById(@PathVariable Long id) {
        log.debug("Fetching form configuration with ID: {}", id);
        FormConfigDTO formConfig = formConfigService.getFormConfigById(id);
        return ResponseEntity.ok(ApiResponse.success(formConfig));
    }

    @GetMapping
    @Operation(summary = "Get all form configurations with pagination")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Form configurations retrieved successfully",
            content = @Content(schema = @Schema(implementation = Page.class)))
    })
    public ResponseEntity<ApiResponse<Page<FormConfigDTO>>> getAllFormConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("Fetching all form configurations");
        Page<FormConfigDTO> formConfigs = formConfigService.getAllFormConfigs(pageable);
        return ResponseEntity.ok(ApiResponse.success(formConfigs));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "204",
            description = "Form configuration deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found")
    })
    public ResponseEntity<Void> deleteFormConfig(
            @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Deleting form configuration with ID: {}", id);
        formConfigService.deleteFormConfig(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{formConfigId}/fields")
    @Operation(summary = "Add a field to a form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Field added successfully",
            content = @Content(schema = @Schema(implementation = FormFieldDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found")
    })
    public ResponseEntity<ApiResponse<FormFieldDTO>> addFormField(
            @PathVariable Long formConfigId,
            @Valid @RequestBody FormFieldDTO fieldDTO,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Adding field '{}' to form configuration with ID: {}", fieldDTO.getFieldName(), formConfigId);
        FormFieldDTO createdField = formConfigService.addFormField(formConfigId, fieldDTO, currentUser);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(createdField, "Field added successfully"));
    }

    @PutMapping("/fields/{fieldId}")
    @Operation(summary = "Update a form field")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Field updated successfully",
            content = @Content(schema = @Schema(implementation = FormFieldDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Field not found")
    })
    public ResponseEntity<ApiResponse<FormFieldDTO>> updateFormField(
            @PathVariable Long fieldId,
            @Valid @RequestBody FormFieldDTO fieldDTO,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Updating form field with ID: {}", fieldId);
        FormFieldDTO updatedField = formConfigService.updateFormField(fieldId, fieldDTO, currentUser);
        return ResponseEntity.ok(ApiResponse.success(updatedField, "Field updated successfully"));
    }

    @DeleteMapping("/fields/{fieldId}")
    @Operation(summary = "Remove a field from a form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "204",
            description = "Field removed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Field not found")
    })
    public ResponseEntity<Void> removeFormField(
            @PathVariable Long fieldId,
            @Parameter(hidden = true) @AuthenticationPrincipal User currentUser) {
        
        log.info("Removing form field with ID: {}", fieldId);
        formConfigService.removeFormField(fieldId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{formConfigId}/fields")
    @Operation(summary = "Get all fields for a form configuration")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Fields retrieved successfully",
            content = @Content(schema = @Schema(implementation = FormFieldDTO.class, type = "array"))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found")
    })
    public ResponseEntity<ApiResponse<List<FormFieldDTO>>> getFormFields(@PathVariable Long formConfigId) {
        log.debug("Fetching all fields for form configuration with ID: {}", formConfigId);
        List<FormFieldDTO> fields = formConfigService.getFormFields(formConfigId);
        return ResponseEntity.ok(ApiResponse.success(fields));
    }

    @GetMapping("/entity-type/{entityType}")
    @Operation(summary = "Get a form configuration by entity type")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Form configuration found",
            content = @Content(schema = @Schema(implementation = FormConfigDTO.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found for the given entity type")
    })
    public ResponseEntity<ApiResponse<FormConfigDTO>> getFormConfigByEntityType(
            @PathVariable String entityType) {
        
        log.debug("Fetching form configuration for entity type: {}", entityType);
        FormConfigDTO formConfig = formConfigService.getFormConfigByEntityType(entityType);
        return ResponseEntity.ok(ApiResponse.success(formConfig));
    }

    @GetMapping("/entity-type/{entityType}/fields")
    @Operation(summary = "Get all fields for a form configuration by entity type")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Fields retrieved successfully",
            content = @Content(schema = @Schema(implementation = FormFieldDTO.class, type = "array"))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Form configuration not found for the given entity type")
    })
    public ResponseEntity<ApiResponse<List<FormFieldDTO>>> getFormFieldsByEntityType(
            @PathVariable String entityType) {
        
        log.debug("Fetching fields for entity type: {}", entityType);
        List<FormFieldDTO> fields = formConfigService.getFormFieldsByEntityType(entityType);
        return ResponseEntity.ok(ApiResponse.success(fields));
    }

    @GetMapping("/exists/entity-type/{entityType}")
    @Operation(summary = "Check if a form configuration exists for the given entity type")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Check completed successfully")
    })
    public ResponseEntity<ApiResponse<Boolean>> existsByEntityType(@PathVariable String entityType) {
        log.debug("Checking if form configuration exists for entity type: {}", entityType);
        boolean exists = formConfigService.existsByEntityType(entityType);
        return ResponseEntity.ok(ApiResponse.success(exists));
    }
}
