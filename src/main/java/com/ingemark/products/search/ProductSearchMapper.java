package com.ingemark.products.search;

import com.ingemark.products.dto.ProductSearchRequest;
import org.springframework.stereotype.Component;

@Component
public class ProductSearchMapper {

  public ProductSearchCriteria toCriteria(ProductSearchRequest dto) {
    return new ProductSearchCriteria(
        dto.getAvailable(),
        dto.getMinPrice(),
        dto.getMaxPrice(),
        dto.getSortBy(),
        dto.getSortDir(),
        dto.getPage(),
        dto.getSize());
  }
}
