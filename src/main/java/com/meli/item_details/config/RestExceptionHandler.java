package com.meli.item_details.config;

import com.meli.item_details.api.exception.FileStorageException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Global exception handler for REST controllers.
 * Handles various exceptions and returns appropriate HTTP responses.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    public static final String TIMETAMP = "timetamp";
    public static final String STATUS = "status";
    public static final String ERROR = "error";
    public static final String MESSAGE = "message";

    /**
     * Handles NoSuchElementException and returns a 404 Not Found response.
     *
     * @param e the exception
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> notFoundException(NoSuchElementException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        Map.of(
                                TIMETAMP, OffsetDateTime.now().toString(),
                                STATUS, 404,
                                ERROR, "Not Found",
                                MESSAGE, e.getMessage())
                );
    }

    /**
     * Handles MethodArgumentNotValidException and returns a 400 Bad Request response.
     *
     * @param e the exception
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> badRequestException(MethodArgumentNotValidException e) {
        return ResponseEntity
                .badRequest()
                .body(
                        Map.of(
                                TIMETAMP, OffsetDateTime.now().toString(),
                                STATUS, 400,
                                ERROR, "Bad Request",
                                MESSAGE, e.getMessage())
                );
    }

    /**
     * Handles FileStorageException and returns a 500 Internal Server Error response.
     *
     * @param e the exception
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<Map<String, Object>> genericException(FileStorageException e) {
        return ResponseEntity
                .internalServerError()
                .body(
                        Map.of(
                                TIMETAMP, OffsetDateTime.now().toString(),
                                STATUS, 500,
                                ERROR, "File Storage Error",
                                MESSAGE, e.getMessage())
                );
    }

    /**
     * Handles ConstraintViolationException and returns a 400 Bad Request response with validation errors.
     *
     * @param e the exception
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> constraintViolationException(ConstraintViolationException e) {
        var errors = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();

        return ResponseEntity
                .badRequest()
                .body(
                        Map.of(
                                TIMETAMP, OffsetDateTime.now().toString(),
                                STATUS, 400,
                                ERROR, "Bad Request",
                                MESSAGE, e.getMessage(),
                                "details", errors)
                );
    }
}
