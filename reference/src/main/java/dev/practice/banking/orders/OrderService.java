package dev.practice.banking.orders;

import dev.practice.banking.common.Problems.Conflict;
import dev.practice.banking.common.Problems.Missing;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {
    public record FillResult(OrderView order, boolean created) {}

    private final OrderRepository orders;
    private final FillRepository fills;

    public OrderService(OrderRepository orders, FillRepository fills) {
        this.orders = orders;
        this.fills = fills;
    }

    @Transactional
    public OrderView open(OrderInput input) {
        return OrderView.of(orders.save(new TradeOrder(input)));
    }

    public OrderView get(long id) {
        return OrderView.of(orders.findById(id).orElseThrow(() -> missing(id)));
    }

    @Transactional
    public FillResult execute(long id, OrderInput.Execution input) {
        // Every fill writer locks the same parent row before reading prior executions.
        TradeOrder order = orders.lockById(id).orElseThrow(() -> missing(id));
        var previous = fills.findByOrderIdAndExecutionRef(id, input.executionRef());
        if (previous.isPresent()) {
            if (previous.get().quantity != input.quantity()) {
                throw new Conflict("Execution reference already used with a different quantity.");
            }
            return new FillResult(OrderView.of(order), false);
        }
        order.apply(input.quantity());
        fills.save(new Fill(order, input));
        return new FillResult(OrderView.of(order), true);
    }

    public List<OrderView.FillView> listFills(long id) {
        if (!orders.existsById(id)) throw missing(id);
        return fills.findByOrderIdOrderByIdAsc(id).stream().map(OrderView.FillView::of).toList();
    }

    private Missing missing(long id) { return new Missing("Order " + id + " was not found."); }
}
