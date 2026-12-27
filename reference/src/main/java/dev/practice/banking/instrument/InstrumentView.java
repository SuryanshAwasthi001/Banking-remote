package dev.practice.banking.instrument;

public record InstrumentView(Long id, String isin, String name, Instrument.Type type, String currency) {
    static InstrumentView of(Instrument i) {
        return new InstrumentView(i.id, i.isin, i.name, i.type, i.currency);
    }
}
