package com.ingemark.products_service.exception;

import lombok.Getter;

@Getter
public class ExternalApiException extends RuntimeException {
  private final ErrorCode code;

  public ExternalApiException(ErrorCode code, String message) {
    super(message);
    this.code = code;
  }

  public ExternalApiException(ErrorCode code, String message, Throwable cause) {
    super(message, cause);
    this.code = code;
  }
}
