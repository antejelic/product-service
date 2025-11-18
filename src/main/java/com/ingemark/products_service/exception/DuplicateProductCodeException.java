package com.ingemark.products_service.exception;

public class DuplicateProductCodeException extends RuntimeException {

  public DuplicateProductCodeException(String code) {
    super("Product code already exists: " + code);
  }
}
