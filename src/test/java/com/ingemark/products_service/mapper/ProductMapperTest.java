package com.ingemark.products_service.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.model.Product;
import com.ingemark.products_service.service.ExchangeRateService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class ProductMapperTest {

  @Autowired ProductMapper mapper;

  @MockitoBean ExchangeRateService exchangeRateService;

  @Test
  void toResponseShouldMapFieldsCorrectly() {
    // given
    when(exchangeRateService.convertEurToUsd(BigDecimal.TEN)).thenReturn(BigDecimal.valueOf(11.5));

    Product product = new Product();
    product.setId(1L);
    product.setCode("PRD0000001");
    product.setName("Keyboard");
    product.setPriceEur(BigDecimal.TEN);
    product.setAvailable(true);

    // when
    ProductResponse response = mapper.toResponse(product);

    // then
    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.code()).isEqualTo("PRD0000001");
    assertThat(response.name()).isEqualTo("Keyboard");
    assertThat(response.priceEur()).isEqualByComparingTo(BigDecimal.TEN);
    assertThat(response.priceUsd()).isEqualByComparingTo(BigDecimal.valueOf(11.5));
    assertThat(response.isAvailable()).isTrue();

    verify(exchangeRateService).convertEurToUsd(BigDecimal.TEN);
  }

  @Test
  void toEntityShouldMapFieldsCorrectly() {
    // given
    ProductCreateRequest req =
        new ProductCreateRequest("PRD0000001", "Keyboard", BigDecimal.TEN, true);
    // when / then
    Product product = mapper.toEntity(req);

    assertThat(product.getCode()).isEqualTo("PRD0000001");
    assertThat(product.getName()).isEqualTo("Keyboard");
    assertThat(product.getPriceEur()).isEqualByComparingTo(BigDecimal.TEN);
    assertThat(product.isAvailable()).isTrue();
  }
}
