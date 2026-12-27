package dev.practice.banking.instrument;

import dev.practice.banking.common.Problems.Missing;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InstrumentService {
    private final InstrumentRepository instruments;

    public InstrumentService(InstrumentRepository instruments) {
        this.instruments = instruments;
    }

    @Transactional
    public InstrumentView create(InstrumentInput input) {
        return InstrumentView.of(instruments.save(new Instrument(input)));
    }

    public InstrumentView get(long id) { return InstrumentView.of(find(id)); }

    public List<InstrumentView> list(Instrument.Type type) {
        var rows = type == null ? instruments.findAllByOrderByIdAsc()
                                : instruments.findAllByTypeOrderByIdAsc(type);
        return rows.stream().map(InstrumentView::of).toList();
    }

    @Transactional
    public InstrumentView replace(long id, InstrumentInput input) {
        var row = find(id);
        row.replace(input); // Managed entity. JPA writes the changes at flush.
        return InstrumentView.of(row);
    }

    @Transactional
    public void delete(long id) {
        instruments.delete(find(id));
    }

    private Instrument find(long id) {
        return instruments.findById(id).orElseThrow(() -> new Missing("Instrument " + id + " was not found."));
    }
}
