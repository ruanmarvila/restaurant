package dev.ruancmm.restaurant.core.exception;

import org.springframework.http.HttpStatus;

public final class InactiveResourceException extends BusinessException {

    public InactiveResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }

}
