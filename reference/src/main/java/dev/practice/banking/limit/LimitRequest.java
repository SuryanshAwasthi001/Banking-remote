package dev.practice.banking.limit;

import dev.practice.banking.common.Problems.Conflict;
import dev.practice.banking.common.Problems.Forbidden;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "limit_requests")
public class LimitRequest {
    public enum Status { PENDING, APPROVED, REJECTED }
    public enum Decision { APPROVE, REJECT }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Version long version;
    @Column(nullable = false, length = 40) String counterparty;
    @Column(nullable = false, precision = 18, scale = 2) BigDecimal amount;
    @Column(nullable = false, length = 40) String requestedBy;
    @Column(length = 40) String reviewedBy;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Status status = Status.PENDING;

    protected LimitRequest() {}

    LimitRequest(LimitInput input, String maker) {
        counterparty = input.counterparty();
        amount = input.amount();
        requestedBy = maker;
    }

    void decide(Decision decision, String checker) {
        if (status != Status.PENDING) throw new Conflict("A decision was already recorded.");
        if (requestedBy.equals(checker)) throw new Forbidden("The maker cannot review this request.");
        status = switch (decision) {
            case APPROVE -> Status.APPROVED;
            case REJECT -> Status.REJECTED;
        };
        reviewedBy = checker;
    }
}
