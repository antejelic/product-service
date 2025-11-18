package com.ingemark.products_service.dto;

import com.ingemark.products_service.exception.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

@Schema(description = "Standard error response")
public record ErrorResponse(
    @Schema(description = "Error code representing the type of error", example = "NOT_FOUND")
        ErrorCode error,
    @Schema(description = "Human-readable error message", example = "Product not found with id=1")
        String message,
    @Schema(
            description = "Optional details, e.g., field errors",
            example = "{'priceEur':'must be >= 0'}")
        Map<String, String> details,
    @Schema(description = "Request path that caused the error", example = "/api/v1/products/1")
        String path,
    @Schema(description = "HTTP status code", example = "404") int status,
    @Schema(description = "Timestamp when the error occurred", example = "2025-11-18T14:30:00Z")
        Instant timestamp) {}
