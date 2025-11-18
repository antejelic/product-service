package com.ingemark.products_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Response DTO representing a product with EUR and USD prices")
public record ProductResponse(
    @Schema(description = "Unique identifier of the product", example = "1") Long id,
    @Schema(description = "Unique product code, exactly 10 characters", example = "PROD123456")
        String code,
    @Schema(description = "Name of the product", example = "Laptop") String name,
    @Schema(description = "Price in EUR", example = "499.99") BigDecimal priceEur,
    @Schema(description = "Price in USD, converted using latest exchange rate", example = "520.49")
        BigDecimal priceUsd,
    @Schema(description = "Availability of the product", example = "true") boolean isAvailable) {}
