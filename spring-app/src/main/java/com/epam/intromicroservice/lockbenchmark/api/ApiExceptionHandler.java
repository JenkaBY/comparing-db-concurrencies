package com.epam.intromicroservice.lockbenchmark.api;

import com.epam.intromicroservice.lockbenchmark.support.AccountNotFoundException;
import com.epam.intromicroservice.lockbenchmark.support.RedLockUnavailableException;
import com.epam.intromicroservice.lockbenchmark.support.SerializableTransferFailedException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiError> handleAccountNotFound(AccountNotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, SerializableTransferFailedException.class})
    public ResponseEntity<ApiError> handleConcurrencyFailure(RuntimeException exception) {
        return build(HttpStatus.CONFLICT, "CONCURRENCY_CONFLICT", exception.getMessage());
    }

    @ExceptionHandler(RedLockUnavailableException.class)
    public ResponseEntity<ApiError> handleRedLockUnavailable(RedLockUnavailableException exception) {
        return build(HttpStatus.LOCKED, "REDLOCK_UNAVAILABLE", exception.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MissingRequestHeaderException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception exception) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> error instanceof FieldError fieldError
                        ? fieldError.getField() + " " + fieldError.getDefaultMessage()
                        : error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(code, message, Instant.now()));
    }
}
