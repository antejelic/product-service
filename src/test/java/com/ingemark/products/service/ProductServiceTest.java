package com.ingemark.products.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.ingemark.products.dto.PagedResponse;
import com.ingemark.products.dto.ProductResponse;
import com.ingemark.products.mapper.ProductMapper;
import com.ingemark.products.model.Product;
import com.ingemark.products.repository.ProductRepository;
import com.ingemark.products.search.ProductSearchCriteria;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

class ProductServiceTest {

  ProductRepository repo;
  ProductMapper mapper;
  ProductService service;

  @BeforeEach
  void setUp() {
    repo = mock(ProductRepository.class);
    mapper = mock(ProductMapper.class);
    service = new ProductService(repo, mapper);
  }

  @Test
  void getAllShouldReturnPagedProducts() {
    // Given
    Product p1 = new Product();
    p1.setId(1L);
    p1.setCode("PRD0000001");
    p1.setName("Keyboard");
    p1.setPriceEur(BigDecimal.TEN);
    p1.setAvailable(true);

    Page<Product> page = new PageImpl<>(List.of(p1));

    when(repo.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
    when(mapper.toResponse(p1))
        .thenReturn(
            new ProductResponse(
                1L, "PRD0000001", "Keyboard", BigDecimal.TEN, BigDecimal.valueOf(11), true));

    // When
    ProductSearchCriteria criteria =
        new ProductSearchCriteria(true, null, null, "id", "asc", 0, 10);

    PagedResponse<ProductResponse> result = service.getAll(criteria);

    // Then
    assertThat(result.content()).hasSize(1);
    ProductResponse resp = result.content().get(0);
    assertThat(resp.code()).isEqualTo("PRD0000001");
    assertThat(resp.name()).isEqualTo("Keyboard");
    assertThat(resp.isAvailable()).isTrue();

    verify(repo, times(1)).findAll(any(Specification.class), any(Pageable.class));
    verify(mapper, times(1)).toResponse(p1);
  }
}
