package dev.practice.banking.trade;

import java.math.BigDecimal;
import java.time.Instant;

public record AuditView(TradeAudit.Action action, String actor, Instant occurredAt,
                        BigDecimal oldPrice, BigDecimal newPrice) {
    static AuditView of(TradeAudit row) {
        return new AuditView(row.action, row.actor, row.occurredAt, row.oldPrice, row.newPrice);
    }
}
