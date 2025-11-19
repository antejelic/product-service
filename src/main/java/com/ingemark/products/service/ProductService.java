package com.ingemark.products.service;

import com.ingemark.products.dto.PagedResponse;
import com.ingemark.products.dto.ProductCreateRequest;
import com.ingemark.products.dto.ProductResponse;
import com.ingemark.products.exception.DuplicateProductCodeException;
import com.ingemark.products.exception.ProductNotFoundException;
import com.ingemark.products.mapper.ProductMapper;
import com.ingemark.products.model.Product;
import com.ingemark.products.repository.ProductRepository;
import com.ingemark.products.search.ProductSearchCriteria;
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

  public PagedResponse<ProductResponse> getAll(ProductSearchCriteria criteria) {

    Pageable pageable = buildPageable(criteria);
    Specification<Product> spec = buildSpecification(criteria);

    Page<Product> page = repo.findAll(spec, pageable);

    List<ProductResponse> content = page.getContent().stream().map(mapper::toResponse).toList();

    return new PagedResponse<>(
        content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
  }

  private Pageable buildPageable(ProductSearchCriteria criteria) {
    Sort.Direction direction =
        "desc".equalsIgnoreCase(criteria.sortDir()) ? Sort.Direction.DESC : Sort.Direction.ASC;

    return PageRequest.of(criteria.page(), criteria.size(), Sort.by(direction, criteria.sortBy()));
  }

  private Specification<Product> buildSpecification(ProductSearchCriteria criteria) {
    Specification<Product> spec = (root, query, cb) -> null;

    if (criteria.available() != null) {
      spec = spec.and((root, query, cb) -> cb.equal(root.get("available"), criteria.available()));
    }

    if (criteria.minPrice() != null) {
      spec =
          spec.and(
              (root, query, cb) ->
                  cb.greaterThanOrEqualTo(root.get("priceEur"), criteria.minPrice()));
    }

    if (criteria.maxPrice() != null) {
      spec =
          spec.and(
              (root, query, cb) -> cb.lessThanOrEqualTo(root.get("priceEur"), criteria.maxPrice()));
    }

    return spec;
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
