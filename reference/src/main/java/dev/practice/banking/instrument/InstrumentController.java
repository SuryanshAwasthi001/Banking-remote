package dev.practice.banking.instrument;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/instruments")
public class InstrumentController {
    private final InstrumentService service;

    public InstrumentController(InstrumentService service) {
        this.service = service;
    }

    @PostMapping @ResponseStatus(CREATED)
    public InstrumentView create(@Valid @RequestBody InstrumentInput body) {
        return service.create(body);
    }

    @GetMapping("/{id}")
    public InstrumentView get(@PathVariable long id) { return service.get(id); }

    @GetMapping
    public List<InstrumentView> list(@RequestParam(required = false) Instrument.Type type) {
        return service.list(type);
    }

    @PutMapping("/{id}")
    public InstrumentView replace(@PathVariable long id, @Valid @RequestBody InstrumentInput body) {
        return service.replace(id, body);
    }

    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }
}
