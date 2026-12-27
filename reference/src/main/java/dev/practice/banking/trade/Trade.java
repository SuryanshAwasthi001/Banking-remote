package dev.practice.banking.trade;

import dev.practice.banking.common.Problems.Conflict;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "trades")
public class Trade {
    public enum Side { BUY, SELL }
    public enum Status { BOOKED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Version long version;
    @Column(nullable = false, length = 12) String symbol;
    @Enumerated(EnumType.STRING) @Column(nullable = false) Side side;
    @Column(nullable = false) int quantity;
    @Column(nullable = false, precision = 19, scale = 4) BigDecimal price;
    @Enumerated(EnumType.STRING) @Column(nullable = false) Status status = Status.BOOKED;

    protected Trade() {}

    Trade(TradeInput input) {
        symbol = input.symbol();
        side = input.side();
        quantity = input.quantity();
        price = input.price();
    }

    boolean changePrice(BigDecimal next) {
        if (status == Status.CANCELLED) throw new Conflict("Cannot amend a cancelled trade.");
        if (price.compareTo(next) == 0) return false;
        price = next;
        return true;
    }

    boolean cancel() {
        if (status == Status.CANCELLED) return false;
        status = Status.CANCELLED;
        return true;
    }
}
