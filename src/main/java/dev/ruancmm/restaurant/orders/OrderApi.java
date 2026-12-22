package dev.ruancmm.restaurant.orders;

public interface OrderApi {

    BillSummary getPayableBill(Long orderId);
    void markPaid(Long orderId);
}