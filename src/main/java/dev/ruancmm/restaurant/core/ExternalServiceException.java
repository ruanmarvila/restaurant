package dev.ruancmm.restaurant.core;

import org.springframework.http.HttpStatus;

public class ExternalServiceException extends RuntimeException {

    private HttpStatus status = HttpStatus.BAD_GATEWAY;

    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpStatus getStatus() {
        return status;
    }
}