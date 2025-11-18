package com.ingemark.products_service.exception;

import lombok.Getter;

@Getter
public class InputValidationException extends RuntimeException {

  private final ErrorCode code;

  public InputValidationException(ErrorCode code, String message) {
    super(message);
    this.code = code;
  }
}
