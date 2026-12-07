package dev.ruancmm.restaurant.core.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
    Instant timestamp,
    Integer status,
    String error,
    List<String> messages 
) {
}
