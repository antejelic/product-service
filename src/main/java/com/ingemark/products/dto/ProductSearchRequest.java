package com.ingemark.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Request DTO for filtering, sorting, and paging products")
public class ProductSearchRequest {

  @Schema(description = "Page number (zero-based)", example = "0", defaultValue = "0")
  private int page = 0;

  @Schema(description = "Number of items per page", example = "10", defaultValue = "10")
  private int size = 10;

  @Schema(description = "Field to sort by", example = "id", defaultValue = "id")
  private String sortBy = "id";

  @Schema(description = "Sort direction (asc or desc)", example = "asc", defaultValue = "asc")
  private String sortDir = "asc";

  @Schema(description = "Filter by availability", example = "true")
  private Boolean available;

  @Schema(description = "Minimum price in EUR", example = "100.00")
  private BigDecimal minPrice;

  @Schema(description = "Maximum price in EUR", example = "999.99")
  private BigDecimal maxPrice;
}
