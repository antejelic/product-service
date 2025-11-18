package com.ingemark.products_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "Request DTO for creating a new product")
public record ProductCreateRequest(
    @Schema(description = "Unique product code, exactly 10 characters", example = "PROD123456")
        @NotBlank
        @Size(min = 10, max = 10, message = "Code must be exactly 10 characters")
        String code,
    @Schema(description = "Name of the product", example = "Laptop")
        @NotBlank(message = "Name must not be blank")
        String name,
    @Schema(description = "Price in EUR, must be >= 0", example = "499.99")
        @NotNull
        @DecimalMin(value = "0.0", inclusive = true, message = "Price EUR must be >= 0")
        BigDecimal priceEur,
    @Schema(description = "Availability of the product", example = "true") boolean isAvailable) {}
