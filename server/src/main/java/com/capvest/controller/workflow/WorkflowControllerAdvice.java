package com.capvest.controller.workflow;

import com.capvest.dto.ApiResponse;
import com.capvest.exception.WorkflowException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

/**
 * Controller advice for handling workflow-specific exceptions.
 */
@ControllerAdvice(basePackages = "com.capvest.controller.workflow")
public class WorkflowControllerAdvice {

    /**
     * Handles WorkflowException and returns a standardized error response.
     *
     * @param ex the WorkflowException that was thrown
     * @param request the current web request
     * @return a ResponseEntity containing the error details
     */
    @ExceptionHandler(WorkflowException.class)
    public ResponseEntity<ApiResponse<Void>> handleWorkflowException(WorkflowException ex, WebRequest request) {
        ApiResponse<Void> response = new ApiResponse<>(
            false,
            ex.getMessage(),
            null,
            LocalDateTime.now(),
            request.getDescription(false).replace("uri=", "")
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles all other exceptions and returns a generic error response.
     *
     * @param ex the Exception that was thrown
     * @param request the current web request
     * @return a ResponseEntity containing the error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleAllExceptions(Exception ex, WebRequest request) {
        ApiResponse<Void> response = new ApiResponse<>(
            false,
            "An error occurred while processing the workflow request: " + ex.getMessage(),
            null,
            LocalDateTime.now(),
            request.getDescription(false).replace("uri=", "")
        );
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
