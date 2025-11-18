package com.ingemark.products_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Paged response wrapper containing content and pagination metadata")
public record PagedResponse<T>(
    @Schema(description = "List of items for the current page") List<T> content,
    @Schema(description = "Current page number (zero-based)", example = "0") int page,
    @Schema(description = "Number of items per page", example = "20") int size,
    @Schema(description = "Total number of elements across all pages", example = "100")
        long totalElements,
    @Schema(description = "Total number of pages", example = "5") int totalPages) {}
