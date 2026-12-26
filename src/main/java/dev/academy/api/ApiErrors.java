package dev.academy.api;

import dev.academy.service.Failure;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;

@RestControllerAdvice
public class ApiErrors {
  @ExceptionHandler(Failure.class)
  ProblemDetail domain(Failure failure) {
    HttpStatus status =
        switch (failure.kind()) {
          case MISSING -> HttpStatus.NOT_FOUND;
          case INVALID -> HttpStatus.BAD_REQUEST;
          case FORBIDDEN -> HttpStatus.FORBIDDEN;
          case CONFLICT -> HttpStatus.CONFLICT;
        };
    return ProblemDetail.forStatusAndDetail(status, failure.getMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ProblemDetail integrity() {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "Duplicate value or a record still referenced by related data");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail validation(MethodArgumentNotValidException e) {
    return invalid(
        e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + " " + f.getDefaultMessage())
            .sorted()
            .collect(Collectors.joining(", ")));
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  ProblemDetail header(MissingRequestHeaderException e) {
    return invalid("Missing header " + e.getHeaderName());
  }

  @ExceptionHandler({
    HandlerMethodValidationException.class,
    MethodArgumentTypeMismatchException.class
  })
  ProblemDetail identifier() {
    return invalid("IDs must be positive integers");
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ProblemDetail malformed() {
    return invalid("Invalid request body. Check field names, types and allowed values.");
  }

  private ProblemDetail invalid(String message) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, message);
  }
}
