package com.ingemark.products.search;

import java.math.BigDecimal;

public record ProductSearchCriteria(
    Boolean available,
    BigDecimal minPrice,
    BigDecimal maxPrice,
    String sortBy,
    String sortDir,
    int page,
    int size) {}
