package com.example.creditprofile.common.web;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.common.exception.TradelineNotFoundException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Maps exceptions to RFC 9457 {@link ProblemDetail} responses ({@code type: about:blank}).
 * Submitted values are never echoed in {@code detail} or {@code errors[]}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String ERRORS_PROPERTY = "errors";

    /** RFC 9457 default problem type; set explicitly because Spring 7 leaves {@code type} null. */
    private static final URI ABOUT_BLANK = URI.create("about:blank");

    /** Cross-field constraint property names normalized to the client-facing field (CR-003). */
    private static final Map<String, String> FIELD_ALIASES = Map.of(
        "creditLimitValidForAccountType", "creditLimit"
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> new FieldError(normalizeField(error.getField()), error.getDefaultMessage()))
            .toList();
        return validationProblem(errors);
    }

    @ExceptionHandler(DomainValidationException.class)
    public ProblemDetail handleDomainValidation(DomainValidationException ex) {
        return validationProblem(List.of(new FieldError(normalizeField(ex.getField()), ex.getMessage())));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleNotReadable(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    @ExceptionHandler(ConsumerNotFoundException.class)
    public ProblemDetail handleConsumerNotFound(ConsumerNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Consumer not found");
    }

    @ExceptionHandler(TradelineNotFoundException.class)
    public ProblemDetail handleTradelineNotFound(TradelineNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Tradeline not found");
    }

    /** Malformed UUID path variables are treated as unknown resources (AS-03). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception of type {}", ex.getClass().getName());
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private static ProblemDetail validationProblem(List<FieldError> errors) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Validation failed");
        problem.setProperty(ERRORS_PROPERTY, errors);
        return problem;
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(ABOUT_BLANK);
        return problem;
    }

    private static String normalizeField(String field) {
        return FIELD_ALIASES.getOrDefault(field, field);
    }

    /** Field-level validation error: field name and message only, never the rejected value. */
    public record FieldError(String field, String message) {}
}
