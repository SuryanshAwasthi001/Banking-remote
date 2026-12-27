package dev.practice.banking.trade;

import java.util.List;
import org.springframework.data.repository.Repository;

// Keep update and delete operations out of the audit service's API.
interface TradeAuditRepository extends Repository<TradeAudit, Long> {
    TradeAudit save(TradeAudit event);
    List<TradeAudit> findByTradeIdOrderByIdAsc(long tradeId);
}
