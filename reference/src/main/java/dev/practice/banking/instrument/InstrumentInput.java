package dev.practice.banking.instrument;

import jakarta.validation.constraints.*;

public record InstrumentInput(
    @NotNull @Pattern(regexp = "[A-Z]{2}[A-Z0-9]{9}[0-9]") String isin,
    @NotBlank @Size(max = 100) String name,
    @NotNull Instrument.Type type,
    @NotNull @Pattern(regexp = "[A-Z]{3}") String currency
) {}
