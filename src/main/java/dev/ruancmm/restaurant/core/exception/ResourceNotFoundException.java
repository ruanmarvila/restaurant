package dev.ruancmm.restaurant.core.exception;

import org.springframework.http.HttpStatus;

public final class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }

}
