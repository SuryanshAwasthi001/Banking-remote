package dev.practice.banking.orders;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    @PostMapping @ResponseStatus(CREATED)
    public OrderView open(@Valid @RequestBody OrderInput body) {
        return service.open(body);
    }

    @GetMapping("/{id}")
    public OrderView get(@PathVariable long id) { return service.get(id); }

    @PostMapping("/{id}/fills")
    public ResponseEntity<OrderView> execute(@PathVariable long id,
            @Valid @RequestBody OrderInput.Execution body) {
        var result = service.execute(id, body);
        return ResponseEntity.status(result.created() ? CREATED : OK).body(result.order());
    }

    @GetMapping("/{id}/fills")
    public List<OrderView.FillView> list(@PathVariable long id) { return service.listFills(id); }
}
