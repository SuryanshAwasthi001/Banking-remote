package dev.practice.banking.instrument;

import jakarta.persistence.*;

@Entity
public class Instrument {
    public enum Type { EQUITY, BOND }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, unique = true, length = 12)
    String isin;
    @Column(nullable = false, length = 100)
    String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Type type;
    @Column(nullable = false, length = 3)
    String currency;

    protected Instrument() {}

    Instrument(InstrumentInput input) { replace(input); }

    void replace(InstrumentInput input) {
        isin = input.isin();
        name = input.name().strip();
        type = input.type();
        currency = input.currency();
    }
}
