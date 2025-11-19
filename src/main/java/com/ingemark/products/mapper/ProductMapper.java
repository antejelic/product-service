package com.ingemark.products.mapper;

import com.ingemark.products.dto.ProductCreateRequest;
import com.ingemark.products.dto.ProductResponse;
import com.ingemark.products.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
  @Mapping(target = "isAvailable", source = "available")
  ProductResponse toResponse(Product product);

  @Mapping(target = "available", source = "isAvailable")
  Product toEntity(ProductCreateRequest request);
}
