package dev.practice.banking.trade;

import dev.practice.banking.common.Problems.Missing;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.practice.banking.trade.TradeAudit.Action.*;

@Service
@Transactional(readOnly = true)
public class TradeService {
    private final TradeRepository trades;
    private final TradeAuditRepository history;

    public TradeService(TradeRepository trades, TradeAuditRepository history) {
        this.trades = trades;
        this.history = history;
    }

    @Transactional
    public TradeView book(TradeInput input, String actor) {
        Trade trade = trades.save(new Trade(input));
        history.save(new TradeAudit(trade, CREATE, actor, null, trade.price));
        return TradeView.of(trade);
    }

    public TradeView get(long id) { return TradeView.of(find(id)); }

    @Transactional
    public TradeView amend(long id, BigDecimal nextPrice, String actor) {
        Trade trade = find(id);
        BigDecimal before = trade.price;
        if (trade.changePrice(nextPrice)) {
            // Both writes share this transaction. Let a failed insert propagate.
            history.save(new TradeAudit(trade, AMEND, actor, before, trade.price));
        }
        return TradeView.of(trade);
    }

    @Transactional
    public void cancel(long id, String actor) {
        Trade trade = find(id);
        if (trade.cancel()) {
            history.save(new TradeAudit(trade, CANCEL, actor, trade.price, null));
        }
    }

    public List<AuditView> audit(long id) {
        find(id);
        return history.findByTradeIdOrderByIdAsc(id).stream().map(AuditView::of).toList();
    }

    private Trade find(long id) {
        return trades.findById(id).orElseThrow(() -> new Missing("Trade " + id + " was not found."));
    }
}
