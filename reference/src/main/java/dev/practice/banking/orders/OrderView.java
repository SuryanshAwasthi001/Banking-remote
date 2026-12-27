package dev.practice.banking.orders;

public record OrderView(Long id, String symbol, int quantity, int filledQuantity,
                        int remainingQuantity, TradeOrder.Status status) {
    static OrderView of(TradeOrder order) {
        return new OrderView(order.id, order.symbol, order.quantity, order.filledQuantity,
                             order.remaining(), order.status());
    }

    public record FillView(String executionRef, int quantity) {
        static FillView of(Fill fill) { return new FillView(fill.executionRef, fill.quantity); }
    }
}
