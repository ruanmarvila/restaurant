package dev.ruancmm.restaurant.orders.internal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.orders.OrderApi;

@Service
class OrderFacade implements OrderApi {

    private final OrderService orderService;
    private final BillClosingService billService;

    OrderFacade(OrderService orderService, BillClosingService billService) {
        this.orderService = orderService;
        this.billService = billService;
    }

    @Override
    @Transactional(readOnly = true)
    public BillSummary getPayableBill(Long orderId) {
        return billService.getPayable(orderId);
    }

    @Override
    @Transactional
    public void markPaid(Long orderId) {
        orderService.markPaid(orderId);
    }
}
