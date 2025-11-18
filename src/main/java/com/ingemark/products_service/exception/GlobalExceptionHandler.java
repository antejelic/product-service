package com.ingemark.products_service.exception;

import com.ingemark.products_service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(
      ProductNotFoundException ex, HttpServletRequest request) {
    log.warn("Product not found: {}", ex.getMessage());

    ErrorResponse body =
        new ErrorResponse(
            ErrorCode.NOT_FOUND,
            ex.getMessage(),
            null,
            request.getRequestURI(),
            HttpStatus.NOT_FOUND.value(),
            Instant.now());

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  @ExceptionHandler(DuplicateProductCodeException.class)
  public ResponseEntity<ErrorResponse> handleDuplicate(
      DuplicateProductCodeException ex, HttpServletRequest request) {
    log.warn("Duplicate product code: {}", ex.getMessage());

    ErrorResponse body =
        new ErrorResponse(
            ErrorCode.DUPLICATE_CODE,
            ex.getMessage(),
            null,
            request.getRequestURI(),
            HttpStatus.CONFLICT.value(),
            Instant.now());

    return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.toMap(
                    FieldError::getField,
                    fe -> Optional.ofNullable(fe.getDefaultMessage()).orElse("Invalid value"),
                    (a, b) -> b));

    log.debug("Validation failed: {}", details);

    ErrorResponse body =
        new ErrorResponse(
            ErrorCode.VALIDATION_ERROR,
            "Validation failed",
            details,
            request.getRequestURI(),
            HttpStatus.BAD_REQUEST.value(),
            Instant.now());

    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
    log.error("Unexpected error occurred", ex);

    ErrorResponse body =
        new ErrorResponse(
            ErrorCode.INTERNAL_ERROR,
            "Internal server error",
            null,
            request.getRequestURI(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            Instant.now());

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }

  @ExceptionHandler(ExternalApiException.class)
  public ResponseEntity<ErrorResponse> handleExternalApiException(
      ExternalApiException ex, HttpServletRequest request) {
    log.error("External API error: {}", ex.getMessage(), ex);
    ErrorResponse errorResponse =
        new ErrorResponse(
            ex.getCode(),
            ex.getMessage(),
            null,
            request.getRequestURI(),
            HttpStatus.BAD_GATEWAY.value(),
            Instant.now());
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_GATEWAY);
  }

  @ExceptionHandler(InputValidationException.class)
  public ResponseEntity<ErrorResponse> handleInputValidationException(
      InputValidationException ex, HttpServletRequest request) {
    log.warn("Input validation error: {}", ex.getMessage());
    ErrorResponse body =
        new ErrorResponse(
            ex.getCode(),
            ex.getMessage(),
            null,
            request.getRequestURI(),
            HttpStatus.BAD_REQUEST.value(),
            Instant.now());

    return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
  }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        String message = String.format("Invalid value for parameter '%s': %s", ex.getName(), ex.getValue());

        ErrorResponse body = new ErrorResponse(
                ErrorCode.VALIDATION_ERROR,
                message,
                null,
                request.getRequestURI(),
                HttpStatus.BAD_REQUEST.value(),
                Instant.now()
        );

        log.warn("Parameter type mismatch: {}", message, ex);

        return ResponseEntity.badRequest().body(body);
    }
}
