package dev.ruancmm.restaurant.payments.internal;

import dev.ruancmm.restaurant.core.ExternalServiceException;

class GatewayException extends ExternalServiceException {

    GatewayException(String message) {
        super(message);
    }

    GatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}