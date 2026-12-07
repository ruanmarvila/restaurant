package dev.ruancmm.restaurant.core.exception;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalExceptionHandle {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handlerBusinessException(BusinessException ex) {
        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            ex.getStatus().value(),
            "Business error",
            List.of(ex.getMessage())
        );

        return ResponseEntity.status(response.status()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerValidationException(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getFieldErrors()
            .stream()
            .map(field -> { return field.getField() + ": " + field.getDefaultMessage(); })
            .toList();

        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            ex.getStatusCode().value(),
            "Validation error",
            errors
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
    }
}
