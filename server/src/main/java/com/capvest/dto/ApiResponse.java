package com.capvest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard API response format for all endpoints.
 *
 * @param <T> The type of the data included in the response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    /**
     * Indicates whether the request was successful
     */
    private boolean success;
    
    /**
     * A message describing the result of the operation
     */
    private String message;
    
    /**
     * The actual data being returned (if any)
     */
    private T data;
    
    /**
     * Timestamp when the response was generated
     */
    private LocalDateTime timestamp;
    
    /**
     * The path of the request that generated this response
     */
    private String path;
    
    /**
     * Creates a successful response with data.
     *
     * @param <T> The type of the data
     * @param data The data to include in the response
     * @param path The request path
     * @return A successful ApiResponse containing the data
     */
    public static <T> ApiResponse<T> success(T data, String path) {
        return new ApiResponse<>(true, "Operation completed successfully", data, LocalDateTime.now(), path);
    }
    
    /**
     * Creates a successful response with a custom message and data.
     *
     * @param <T> The type of the data
     * @param message The custom success message
     * @param data The data to include in the response
     * @param path The request path
     * @return A successful ApiResponse with the custom message and data
     */
    public static <T> ApiResponse<T> success(String message, T data, String path) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now(), path);
    }
    
    /**
     * Creates an error response with a message.
     *
     * @param <T> The type of the data (usually Void for error responses)
     * @param message The error message
     * @param path The request path
     * @return An error ApiResponse with the message
     */
    public static <T> ApiResponse<T> error(String message, String path) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now(), path);
    }
    
    /**
     * Creates a paginated response.
     *
     * @param <T> The type of the data
     * @param data The paginated data
     * @param totalItems Total number of items across all pages
     * @param totalPages Total number of pages
     * @param currentPage The current page number
     * @param pageSize The number of items per page
     * @param path The request path
     * @return A successful ApiResponse with pagination metadata
     */
    public static <T> ApiResponse<PaginatedResponse<T>> paginated(
            T data, long totalItems, int totalPages, int currentPage, int pageSize, String path) {
        
        PaginationMetadata metadata = new PaginationMetadata(
            totalItems,
            totalPages,
            currentPage,
            pageSize,
            currentPage > 1,
            currentPage < totalPages
        );
        
        PaginatedResponse<T> paginatedResponse = new PaginatedResponse<>(data, metadata);
        return new ApiResponse<>(
            true,
            "Data retrieved successfully",
            paginatedResponse,
            LocalDateTime.now(),
            path
        );
    }
    
    /**
     * Inner class for paginated response data and metadata.
     *
     * @param <T> The type of the data being paginated
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginatedResponse<T> {
        private T data;
        private PaginationMetadata metadata;
    }
    
    /**
     * Inner class for pagination metadata.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationMetadata {
        private long totalItems;
        private int totalPages;
        private int currentPage;
        private int pageSize;
        private boolean hasPrevious;
        private boolean hasNext;
    }
}
