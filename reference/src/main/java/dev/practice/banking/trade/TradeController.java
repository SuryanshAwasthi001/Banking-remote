package dev.practice.banking.trade;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/trades")
public class TradeController {
    private final TradeService service;

    public TradeController(TradeService service) { this.service = service; }

    @PostMapping @ResponseStatus(CREATED)
    public TradeView book(@Valid @RequestBody TradeInput body,
            @RequestHeader("X-User") @Pattern(regexp = "[a-z0-9_-]{1,40}") String actor) {
        return service.book(body, actor);
    }

    @GetMapping("/{id}")
    public TradeView get(@PathVariable long id) { return service.get(id); }

    @PatchMapping("/{id}")
    public TradeView amend(@PathVariable long id, @Valid @RequestBody TradeInput.Amendment body,
            @RequestHeader("X-User") @Pattern(regexp = "[a-z0-9_-]{1,40}") String actor) {
        return service.amend(id, body.price(), actor);
    }

    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public void cancel(@PathVariable long id,
            @RequestHeader("X-User") @Pattern(regexp = "[a-z0-9_-]{1,40}") String actor) {
        service.cancel(id, actor);
    }

    @GetMapping("/{id}/audit")
    public List<AuditView> audit(@PathVariable long id) { return service.audit(id); }
}
