package com.ingemark.products_service.mapper;

import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
  @Mapping(target = "isAvailable", source = "available")
  ProductResponse toResponse(Product product);

  @Mapping(target = "available", source = "isAvailable")
  Product toEntity(ProductCreateRequest request);
}
