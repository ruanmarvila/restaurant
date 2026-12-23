package dev.ruancmm.restaurant.core;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
class GlobalExceptionHandle {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandle.class);

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ErrorResponse> handlerBusinessException(BusinessException ex) {
        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            ex.getStatus().value(),
            ex.getStatus().name(),
            List.of(ex.getMessage())
        );

        return ResponseEntity.status(response.status()).body(response);
    }

    @ExceptionHandler(ExternalServiceException.class)
    ResponseEntity<ErrorResponse> handlerExternalException(ExternalServiceException ex) {
        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            ex.getStatus().value(),
            "BAD_GATEWAY",
            List.of(ex.getMessage(), ex.getCause().toString())
        );

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handlerValidationException(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getFieldErrors()
            .stream()
            .map(field -> { return field.getField() + ": " + field.getDefaultMessage(); })
            .toList();

        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            ex.getStatusCode().value(),
            "UNPROCESSABLE_CONTENT",
            errors
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
    }

    ResponseEntity<ErrorResponse> handlerIntegrityException(DataIntegrityViolationException ex) {
        String sqlState = ex.getMostSpecificCause() instanceof SQLException sql 
            ? sql.getSQLState() 
            : null;

        if ("23505".equals(sqlState) || "23503".equals(sqlState)) {
            log.warn(
                "Integrity conflict (SQLSTATE  {}): {}", sqlState, ex.getMostSpecificCause().getCause()
            );
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(Instant.now(), 409, "CONFLICT", List.of("The operation conflicts with existing data")));
        }
    
        log.error("Unexpected integrity violation (SQLSTATE {})", sqlState, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse(Instant.now(), 500, "INTERNAL_SERVER_ERROR", List.of("Unexpected error")));
    }
}