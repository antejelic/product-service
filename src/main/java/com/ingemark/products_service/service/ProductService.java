package com.ingemark.products_service.service;

import com.ingemark.products_service.dto.PagedResponse;
import com.ingemark.products_service.dto.ProductCreateRequest;
import com.ingemark.products_service.dto.ProductResponse;
import com.ingemark.products_service.exception.DuplicateProductCodeException;
import com.ingemark.products_service.exception.ProductNotFoundException;
import com.ingemark.products_service.mapper.ProductMapper;
import com.ingemark.products_service.model.Product;
import com.ingemark.products_service.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

  private final ProductRepository repo;
  private final ProductMapper mapper;

  public ProductService(ProductRepository repo, ProductMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  public ProductResponse get(Long id) {
    Product product = repo.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    return mapper.toResponse(product);
  }

  public PagedResponse<ProductResponse> getAll(
      int page,
      int size,
      String sortBy,
      String sortDir,
      Boolean available,
      BigDecimal minPrice,
      BigDecimal maxPrice) {
    Sort.Direction direction = Sort.Direction.ASC;
    if ("desc".equalsIgnoreCase(sortDir)) {
      direction = Sort.Direction.DESC;
    }
    Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

    Specification<Product> spec = (root, query, cb) -> null;

    if (available != null) {
      spec = spec.and((root, query, cb) -> cb.equal(root.get("available"), available));
    }
    if (minPrice != null) {
      spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("priceEur"), minPrice));
    }
    if (maxPrice != null) {
      spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("priceEur"), maxPrice));
    }

    Page<Product> productPage = repo.findAll(spec, pageable);

    List<ProductResponse> content =
        productPage.getContent().stream().map(mapper::toResponse).toList();

    return new PagedResponse<>(
        content,
        productPage.getNumber(),
        productPage.getSize(),
        productPage.getTotalElements(),
        productPage.getTotalPages());
  }

  public ProductResponse create(ProductCreateRequest request) {
    if (repo.existsByCode(request.code())) {
      throw new DuplicateProductCodeException(request.code());
    }

    Product product = mapper.toEntity(request);
    Product saved = repo.save(product);
    return mapper.toResponse(saved);
  }
}
