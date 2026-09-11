package com.matias.taskly.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Converts a missing domain User into HTTP 404.
     *
     * UserNotFoundException is used by normal application operations,
     * not by Spring Security's login mechanism.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiError> handleUserNotFound(
            UserNotFoundException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "USER_NOT_FOUND",
                exception.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.NOT_FOUND
        );
    }

    /**
     * Returns a client error when registration uses an existing email.
     */
    @ExceptionHandler(ExistEmailException.class)
    public ResponseEntity<ApiError> handleExistEmailException(
            ExistEmailException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "EMAIL_ALREADY_EXISTS",
                exception.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Collects DTO validation errors produced by @Valid
     * and returns them as one API error.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        List<String> errors = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .toList();

        ApiError error = new ApiError(
                "VALIDATION_ERROR",
                String.join(", ", errors),
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Handles authentication failures produced by Spring Security.
     *
     * We intentionally return the same response whether the email
     * does not exist or the password is incorrect.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(
            BadCredentialsException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "INVALID_CREDENTIALS",
                "Invalid email or password",
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.UNAUTHORIZED
        );
    }

    /**
     * Converts invalid task business data into HTTP 400.
     */
    @ExceptionHandler(InvalidTaskDataException.class)
    public ResponseEntity<ApiError> handleInvalidTaskData(
            InvalidTaskDataException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "TITLE_NOT_BLANK",
                exception.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Returns HTTP 404 when the requested Task does not exist
     * or does not belong to the requested user.
     */
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ApiError> handleTaskNotFoundException(
            TaskNotFoundException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "TASK_NOT_FOUND",
                exception.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return new ResponseEntity<>(
                error,
                HttpStatus.NOT_FOUND
        );
    }

    /**
     * Converts failures from external integrations into HTTP 503,
     * indicating that Taskly itself is available but a dependency failed.
     */
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ApiError> handleExternalApiException(
            ExternalApiException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                "EXTERNAL_API_ERROR",
                exception.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(error);
    }

    /**
     * Formats one validation error so the API response identifies
     * both the invalid field and the reason.
     */
    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField()
                + ": "
                + fieldError.getDefaultMessage();
    }
}