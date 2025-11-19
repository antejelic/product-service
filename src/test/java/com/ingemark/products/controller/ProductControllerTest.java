package com.ingemark.products.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingemark.products.dto.PagedResponse;
import com.ingemark.products.dto.ProductCreateRequest;
import com.ingemark.products.dto.ProductResponse;
import com.ingemark.products.dto.ProductSearchRequest;
import com.ingemark.products.exception.DuplicateProductCodeException;
import com.ingemark.products.exception.ProductNotFoundException;
import com.ingemark.products.search.ProductSearchCriteria;
import com.ingemark.products.search.ProductSearchMapper;
import com.ingemark.products.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper mapper;

  @MockitoBean private ProductService service;

  @MockitoBean private ProductSearchMapper searchMapper;

  @Test
  void createShouldReturn201WhenProductIsCreated() throws Exception {
    // given
    ProductCreateRequest req =
        new ProductCreateRequest("PRD-100000", "Keyboard", BigDecimal.TEN, true);

    ProductResponse response =
        new ProductResponse(
            1L, "PRD-100000", "Keyboard", BigDecimal.TEN, BigDecimal.valueOf(11), true);

    when(service.create(any(ProductCreateRequest.class))).thenReturn(response);
    // when / then
    mockMvc
        .perform(
            post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.code").value("PRD-100000"))
        .andExpect(jsonPath("$.isAvailable").value(true));
  }

  @Test
  void createShouldReturn400WhenBodyInvalid() throws Exception {
    // given
    String invalidJson =
        """
                {
                  "code": "",
                  "name": "",
                  "priceEur": -5
                }
                """;
    // when / then
    mockMvc
        .perform(
            post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(invalidJson))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createShouldReturn409WhenCodeAlreadyExists() throws Exception {
    // given
    ProductCreateRequest req =
        new ProductCreateRequest("PRD-100000", "Keyboard", BigDecimal.TEN, true);

    when(service.create(any(ProductCreateRequest.class)))
        .thenThrow(new DuplicateProductCodeException("PRD-100000"));
    // when / then
    mockMvc
        .perform(
            post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void getProductShouldReturn200WhenProductExists() throws Exception {
    // given
    ProductResponse response =
        new ProductResponse(
            1L, "PRD-100000", "Keyboard", BigDecimal.TEN, BigDecimal.valueOf(11), true);

    when(service.get(1L)).thenReturn(response);
    // when / then
    mockMvc
        .perform(get("/api/v1/products/1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.code").value("PRD-100000"))
        .andExpect(jsonPath("$.isAvailable").value(true));
  }

  @Test
  void getProductShouldReturn404WhenProductDoesNotExist() throws Exception {
    // given
    when(service.get(9999L)).thenThrow(new ProductNotFoundException(9999L));
    // when / then
    mockMvc
        .perform(get("/api/v1/products/9999").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void getProduct_houldReturn400WhenIdIsInvalid() throws Exception {
    // given / when / then
    mockMvc
        .perform(get("/api/v1/products/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getAllShouldReturn200WithDefaultPaging() throws Exception {
    // given
    PagedResponse<ProductResponse> page =
        new PagedResponse<>(
            List.of(
                new ProductResponse(
                    1L, "PRD-100000", "Keyboard", BigDecimal.TEN, BigDecimal.valueOf(11), true)),
            0,
            20,
            1L,
            1);

    when(service.getAll(any(ProductSearchCriteria.class))).thenReturn(page);
    when(searchMapper.toCriteria(any(ProductSearchRequest.class)))
        .thenReturn(new ProductSearchCriteria(true, null, null, "id", "asc", 0, 10));

    // when / then
    mockMvc
        .perform(get("/api/v1/products").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].code").value("PRD-100000"));
  }

  @Test
  void getAllShouldReturn200WhenFilteringByAvailability() throws Exception {
    // given
    PagedResponse<ProductResponse> page =
        new PagedResponse<>(
            List.of(
                new ProductResponse(
                    1L, "PRD-100000", "Keyboard", BigDecimal.TEN, BigDecimal.valueOf(11), true)),
            0,
            20,
            1L,
            1);

    when(service.getAll(any(ProductSearchCriteria.class))).thenReturn(page);
    when(searchMapper.toCriteria(any(ProductSearchRequest.class)))
        .thenReturn(new ProductSearchCriteria(true, null, null, "id", "asc", 0, 10));
    // when / then
    mockMvc
        .perform(get("/api/v1/products?available=true").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].isAvailable").value(true));
  }
}
