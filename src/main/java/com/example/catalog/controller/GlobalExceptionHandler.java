package com.example.catalog.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

/**
 * Centralized error handling for every {@code @RestController} in the service.
 * <p>
 * In a microservices architecture, a <b>consistent, machine-readable error
 * contract</b> across services matters: API gateways, client SDKs and
 * observability tooling can rely on a single shape. This handler therefore
 * returns <b>RFC 7807 Problem Details</b> ({@link ProblemDetail}, built into
 * Spring Boot 3), served as {@code application/problem+json}, instead of the
 * default error body.
 * <p>
 * It also avoids leaking internal details (stack traces) to callers and logs
 * unexpected failures so they remain observable.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Required query parameter is absent, e.g. {@code GET /titles} without {@code ?rating}.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParameter(MissingServletRequestParameterException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Required parameter '%s' is missing".formatted(ex.getParameterName()));
        problem.setTitle("Missing request parameter");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * Parameter present but of the wrong type, e.g. {@code GET /titles?rating=abc}.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Parameter '%s' must be a valid number".formatted(ex.getName()));
        problem.setTitle("Invalid request parameter");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * Fallback for any unhandled exception. Returns a generic 500 without
     * exposing internal details, and logs the real cause for diagnostics.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error while handling request", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred");
        problem.setTitle("Internal server error");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
