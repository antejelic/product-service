package com.ingemark.products_service.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureMockMvc
class ProductIntegrationTest {

  @Container
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16")
          .withDatabaseName("products_db")
          .withUsername("user")
          .withPassword("password");

  @Autowired MockMvc mockMvc;

  @Autowired ObjectMapper mapper;

  @Autowired ProductRepository repository;

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @BeforeEach
  void cleanDb() {
    repository.deleteAll();
  }

  @Test
  void createProductShouldPersistToDbAndReturn201() throws Exception {
    // given
    ProductCreateRequest req =
        new ProductCreateRequest("PRD0000001", "Keyboard", BigDecimal.TEN, true);
    // when / then
    mockMvc
        .perform(
            post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.code").value("PRD0000001"))
        .andExpect(jsonPath("$.name").value("Keyboard"))
        .andExpect(jsonPath("$.isAvailable").value(true));
  }

  @Test
  void getAllShouldReturn200WithPersistedProducts() throws Exception {
    // given
    ProductCreateRequest req =
        new ProductCreateRequest("PRD0000002", "Mouse", BigDecimal.valueOf(15), true);

    mockMvc
        .perform(
            post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
        .andExpect(status().isCreated());

    // when / then
    mockMvc
        .perform(get("/api/v1/products").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].code").value("PRD0000002"))
        .andExpect(jsonPath("$.content[0].name").value("Mouse"))
        .andExpect(jsonPath("$.content[0].isAvailable").value(true));
  }
}
