package io.github.wesleyfebarretos.urlshortener.idgenerator.http.errors;

import io.github.wesleyfebarretos.urlshortener.idgenerator.errors.DomainException;
import io.github.wesleyfebarretos.urlshortener.idgenerator.errors.ErrorCategory;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.List;
import java.util.stream.Stream;

@RestControllerAdvice
@Slf4j
public class ProblemDetailsExceptionHandler extends ResponseEntityExceptionHandler {
    private static final String TYPE_PREFIX = "urn:url-shortener:id-generator:problem:";
    private static final String VALIDATION_CODE = "validation-failed";

    private static HttpStatus toStatus(ErrorCategory category) {
        return switch (category) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case BUSINESS_RULE -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
    }

    private static ProblemDetail validationProblem(ProblemDetail pd, List<InvalidParam> errors) {
        pd.setType(URI.create(TYPE_PREFIX + VALIDATION_CODE));
        pd.setDetail("The request contains invalid parameters.");
        pd.setProperty("code", VALIDATION_CODE);
        pd.setProperty("invalidParams", errors);
        return pd;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status, @NonNull WebRequest request) {

        var fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new InvalidParam(e.getField(), e.getDefaultMessage()));
        var globalErrors = ex.getBindingResult().getGlobalErrors().stream()
                .map(e -> new InvalidParam(e.getObjectName(), e.getDefaultMessage()));

        var pd = validationProblem(ex.getBody(), Stream.concat(fieldErrors, globalErrors).toList());
        return handleExceptionInternal(ex, pd, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status, @NonNull WebRequest request) {

        var errors = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> new InvalidParam(
                                r.getMethodParameter().getParameterName(),
                                e.getDefaultMessage())))
                .toList();

        var pd = validationProblem(ex.getBody(), errors);
        return handleExceptionInternal(ex, pd, headers, status, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        var errors = ex.getConstraintViolations().stream()
                .map(v -> new InvalidParam(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return validationProblem(ProblemDetail.forStatus(HttpStatus.BAD_REQUEST), errors);
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail handleDomain(DomainException ex) {
        var pd = ProblemDetail.forStatusAndDetail(toStatus(ex.getCategory()), ex.getMessage());
        pd.setType(URI.create(TYPE_PREFIX + ex.getCode()));
        pd.setProperty("code", ex.getCode());
        pd.setProperties(ex.getProperties());
        return pd;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");
    }

    record InvalidParam(String name, String reason) {
    }
}