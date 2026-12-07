package dev.ruancmm.restaurant.core.exception;

import org.springframework.http.HttpStatus;

public sealed abstract class BusinessException extends RuntimeException permits ResourceNotFoundException, InactiveResourceException {

    private HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
