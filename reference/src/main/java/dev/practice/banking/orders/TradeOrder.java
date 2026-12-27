package dev.practice.banking.orders;

import dev.practice.banking.common.Problems.Conflict;
import jakarta.persistence.*;

@Entity
@Table(name = "trade_orders")
public class TradeOrder {
    public enum Status { OPEN, PARTIALLY_FILLED, FILLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, length = 12) String symbol;
    @Column(nullable = false) int quantity;
    @Column(nullable = false) int filledQuantity;

    protected TradeOrder() {}

    TradeOrder(OrderInput input) {
        symbol = input.symbol();
        quantity = input.quantity();
    }

    int remaining() { return quantity - filledQuantity; }

    Status status() {
        if (filledQuantity == 0) return Status.OPEN;
        return remaining() == 0 ? Status.FILLED : Status.PARTIALLY_FILLED;
    }

    void apply(int units) {
        // Check against the remainder before adding to avoid integer overflow.
        if (units > remaining()) throw new Conflict("Execution exceeds the remaining quantity.");
        filledQuantity += units;
    }
}
