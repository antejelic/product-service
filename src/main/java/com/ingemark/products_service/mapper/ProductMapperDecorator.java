package com.ingemark.products_service.mapper;

import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.model.Product;
import com.ingemark.products_service.service.ExchangeRateService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class ProductMapperDecorator implements ProductMapper {

  private final ProductMapper delegate;
  private final ExchangeRateService exchangeRateService;

  public ProductMapperDecorator(ProductMapper delegate, ExchangeRateService exchangeRateService) {
    this.delegate = delegate;
    this.exchangeRateService = exchangeRateService;
  }

  @Override
  public ProductResponse toResponse(Product product) {
    ProductResponse response = delegate.toResponse(product);
    return new ProductResponse(
        response.id(),
        response.code(),
        response.name(),
        response.priceEur(),
        exchangeRateService.convertEurToUsd(product.getPriceEur()),
        response.isAvailable());
  }

  @Override
  public Product toEntity(ProductCreateRequest request) {
    return delegate.toEntity(request);
  }
}
