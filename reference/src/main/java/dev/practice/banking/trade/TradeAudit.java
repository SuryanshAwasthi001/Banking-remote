package dev.practice.banking.trade;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "trade_audit")
@Immutable
public class TradeAudit {
    public enum Action { CREATE, AMEND, CANCEL }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trade_id", nullable = false)
    Trade trade;
    @Enumerated(EnumType.STRING) @Column(nullable = false) Action action;
    @Column(nullable = false, length = 40) String actor;
    @Column(nullable = false) Instant occurredAt;
    @Column(precision = 19, scale = 4) BigDecimal oldPrice;
    @Column(precision = 19, scale = 4) BigDecimal newPrice;

    protected TradeAudit() {}

    TradeAudit(Trade trade, Action action, String actor, BigDecimal oldPrice, BigDecimal newPrice) {
        this.trade = trade;
        this.action = action;
        this.actor = actor;
        this.occurredAt = Instant.now();
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
    }
}
