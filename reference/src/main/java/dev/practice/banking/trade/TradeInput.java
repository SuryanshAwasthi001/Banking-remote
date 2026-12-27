package dev.practice.banking.trade;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TradeInput(
    @NotNull @Pattern(regexp = "[A-Z0-9.]{1,12}") String symbol,
    @NotNull Trade.Side side,
    @NotNull @Positive Integer quantity,
    @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal price
) {
    public record Amendment(
        @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal price
    ) {}
}
