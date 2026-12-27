package dev.practice.banking.trade;

import java.math.BigDecimal;

public record TradeView(Long id, String symbol, Trade.Side side, int quantity,
                        BigDecimal price, Trade.Status status) {
    static TradeView of(Trade t) {
        return new TradeView(t.id, t.symbol, t.side, t.quantity, t.price, t.status);
    }
}
