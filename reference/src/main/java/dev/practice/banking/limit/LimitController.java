package dev.practice.banking.limit;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/limit-requests")
public class LimitController {
    private final LimitService service;

    public LimitController(LimitService service) { this.service = service; }

    @PostMapping @ResponseStatus(CREATED)
    public LimitView submit(@Valid @RequestBody LimitInput body,
            @RequestHeader("X-User") @Pattern(regexp = "[a-z0-9_-]{1,40}") String maker) {
        return service.submit(body, maker);
    }

    @GetMapping("/{id}")
    public LimitView get(@PathVariable long id) { return service.get(id); }

    @GetMapping
    public List<LimitView> list(@RequestParam LimitRequest.Status status) {
        return service.list(status);
    }

    @PostMapping("/{id}/decision")
    public LimitView decide(@PathVariable long id, @Valid @RequestBody LimitInput.Review body,
            @RequestHeader("X-User") @Pattern(regexp = "[a-z0-9_-]{1,40}") String checker) {
        return service.decide(id, body.decision(), checker);
    }
}
