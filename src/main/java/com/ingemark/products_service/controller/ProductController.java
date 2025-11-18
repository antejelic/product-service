package com.ingemark.products_service.controller;

import com.ingemark.products_service.dto.ErrorResponse;
import com.ingemark.products_service.dto.PagedResponse;
import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/products")
@Slf4j
@Validated
@Tag(name = "Products", description = "Operations for managing products")
public class ProductController {

  private final ProductService service;

  public ProductController(ProductService service) {
    this.service = service;
  }

  @PostMapping(consumes = "application/json", produces = "application/json")
  @Operation(
      summary = "Create a new product",
      description = "Creates a new product and returns it with EUR and USD prices")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Product created successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Validation error",
            content =
                @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema =
                        @io.swagger.v3.oas.annotations.media.Schema(
                            implementation = ErrorResponse.class))),
        @ApiResponse(
            responseCode = "409",
            description = "Duplicate product code",
            content =
                @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema =
                        @io.swagger.v3.oas.annotations.media.Schema(
                            implementation = ErrorResponse.class)))
      })
  public ResponseEntity<ProductResponse> create(
      @Valid @RequestBody @Parameter(description = "Product to create")
          ProductCreateRequest request) {

    log.info("Creating product with code={}", request.code());

    ProductResponse created = service.create(request);

    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();

    return ResponseEntity.created(location).body(created);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(
      summary = "Get a product by ID",
      description = "Returns a single product with EUR and USD prices")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(
            responseCode = "404",
            description = "Product not found",
            content =
                @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema =
                        @io.swagger.v3.oas.annotations.media.Schema(
                            implementation = ErrorResponse.class)))
      })
  public ResponseEntity<ProductResponse> get(
      @PathVariable @Parameter(description = "ID of the product to fetch", example = "1") Long id) {

    log.debug("Fetching product id={}", id);

    ProductResponse product = service.get(id);
    return ResponseEntity.ok(product);
  }

  @GetMapping
  @Operation(
      summary = "Get all products",
      description =
          "Fetches products with pagination, sorting, and optional filtering by availability or price range")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Products fetched successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters",
            content =
                @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    schema =
                        @io.swagger.v3.oas.annotations.media.Schema(
                            implementation = ErrorResponse.class)))
      })
  public PagedResponse<ProductResponse> getAll(
      @RequestParam(defaultValue = "0")
          @Parameter(description = "Page number (zero-based)", example = "0")
          int page,
      @RequestParam(defaultValue = "10")
          @Parameter(description = "Number of items per page", example = "20")
          int size,
      @RequestParam(defaultValue = "id")
          @Parameter(description = "Field to sort by", example = "id")
          String sortBy,
      @RequestParam(defaultValue = "asc")
          @Parameter(description = "Sort direction (asc or desc)", example = "asc")
          String sortDir,
      @RequestParam(required = false) @Parameter(description = "Filter by availability")
          Boolean available,
      @RequestParam(required = false) @Parameter(description = "Filter by minimum EUR price")
          BigDecimal minPrice,
      @RequestParam(required = false) @Parameter(description = "Filter by maximum EUR price")
          BigDecimal maxPrice) {

    log.debug(
        "Fetching products page={}, size={}, sortBy={}, sortDir={}, available={}, minPrice={}, maxPrice={}",
        page,
        size,
        sortBy,
        sortDir,
        available,
        minPrice,
        maxPrice);

    return service.getAll(page, size, sortBy, sortDir, available, minPrice, maxPrice);
  }
}
