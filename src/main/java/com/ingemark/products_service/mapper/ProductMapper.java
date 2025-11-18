package com.ingemark.products_service.mapper;

import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.model.Product;
import com.ingemark.products_service.service.ExchangeRateService;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class ProductMapper {

  protected ExchangeRateService exchangeRateService;

  @Autowired
  public void setExchangeRateService(ExchangeRateService exchangeRateService) {
    this.exchangeRateService = exchangeRateService;
  }

  @Mapping(target = "isAvailable", source = "available")
  @Mapping(
      target = "priceUsd",
      expression = "java(exchangeRateService.convertEurToUsd(product.getPriceEur()))")
  public abstract ProductResponse toResponse(Product product);

  public abstract Product toEntity(ProductCreateRequest request);
}
