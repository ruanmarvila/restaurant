package dev.ruancmm.restaurant.core.exception;

import org.springframework.http.HttpStatus;

public final class ConflictException extends BusinessException {

    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT);
    }

}
