package dev.practice.banking.orders;

import jakarta.validation.constraints.*;

public record OrderInput(
    @NotNull @Pattern(regexp = "[A-Z0-9.]{1,12}") String symbol,
    @NotNull @Positive Integer quantity
) {
    public record Execution(
        @NotBlank @Size(max = 40) String executionRef,
        @NotNull @Positive Integer quantity
    ) {}
}
