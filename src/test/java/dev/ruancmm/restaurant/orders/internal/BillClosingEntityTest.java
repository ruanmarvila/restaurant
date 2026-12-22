package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BillClosingEntityTest {

    private final Order order = new Order(1L, null, null);
    private final BigDecimal VALUE = BigDecimal.TEN;

    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenSubtotalIsNullOrNegative(BigDecimal subtotal) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new BillClosing(order, subtotal, VALUE, VALUE, VALUE)
        );

        assertEquals("subtotal must be zero or greater", exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenServiceFeeIsNullOrNegative(BigDecimal serviceFee) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new BillClosing(order, VALUE, serviceFee, VALUE, VALUE)
        );

        assertEquals("service fee must be zero or greater", exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenDiscountIsNullOrNegative(BigDecimal discount) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new BillClosing(order, VALUE, VALUE, discount, VALUE)
        );

        assertEquals("discount must be zero or greater", exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenTotalIsNullOrNegative(BigDecimal total) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new BillClosing(order, VALUE, VALUE, VALUE, total)
        );

        assertEquals("total must be zero or greater", exception.getMessage());
    }

    static Stream<BigDecimal> invalidValues() {
        return Stream.of(
            null,
            BigDecimal.valueOf(-1),
            BigDecimal.valueOf(-10),
            new BigDecimal("-0.01")
        );
    }
}
