package dev.practice.banking.limit;

import java.math.BigDecimal;

public record LimitView(Long id, String counterparty, BigDecimal amount,
                        String requestedBy, String reviewedBy, LimitRequest.Status status) {
    static LimitView of(LimitRequest r) {
        return new LimitView(r.id, r.counterparty, r.amount, r.requestedBy, r.reviewedBy, r.status);
    }
}
