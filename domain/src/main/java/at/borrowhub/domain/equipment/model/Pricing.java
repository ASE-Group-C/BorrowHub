package at.borrowhub.domain.equipment.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Pricing(
    BigDecimal dailyRate,
    BigDecimal weekendRate,
    BigDecimal deposit,
    BigDecimal replacementValue
) {

    public Pricing {
        requireNonNegative(dailyRate, "dailyRate");
        requireNonNegative(weekendRate, "weekendRate");
        requireNonNegative(deposit, "deposit");
        requireNonNegative(replacementValue, "replacementValue");

        if (dailyRate.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("dailyRate must not be zero");
        }
    }

    private static void requireNonNegative(final BigDecimal value, final String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }
}
