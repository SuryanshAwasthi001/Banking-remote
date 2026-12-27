package dev.practice.banking.limit;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LimitInput(
    @NotBlank @Size(max = 40) String counterparty,
    @NotNull @Positive @Digits(integer = 16, fraction = 2) BigDecimal amount
) {
    public record Review(@NotNull LimitRequest.Decision decision) {}
}
