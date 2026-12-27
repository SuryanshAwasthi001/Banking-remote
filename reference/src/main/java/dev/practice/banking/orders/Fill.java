package dev.practice.banking.orders;

import jakarta.persistence.*;

@Entity
@Table(name = "fills", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "execution_ref"}))
public class Fill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    TradeOrder order;
    @Column(name = "execution_ref", nullable = false, length = 40)
    String executionRef;
    @Column(nullable = false)
    int quantity;

    protected Fill() {}

    Fill(TradeOrder order, OrderInput.Execution input) {
        this.order = order;
        this.executionRef = input.executionRef();
        this.quantity = input.quantity();
    }
}
