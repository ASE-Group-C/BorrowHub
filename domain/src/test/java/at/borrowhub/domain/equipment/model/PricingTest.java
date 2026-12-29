package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingTest {

    private static final BigDecimal DAILY = new BigDecimal("45.00");
    private static final BigDecimal WEEKEND = new BigDecimal("60.00");
    private static final BigDecimal DEPOSIT = new BigDecimal("200.00");
    private static final BigDecimal REPLACEMENT = new BigDecimal("2500.00");
    private static final BigDecimal NEGATIVE = new BigDecimal("-0.01");

    @Test
    void allowsZeroWeekendRateDepositAndReplacementValue() {
        Pricing pricing = new Pricing(DAILY, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        assertThat(pricing.dailyRate()).isEqualByComparingTo(DAILY);
        assertThat(pricing.weekendRate()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(pricing.deposit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(pricing.replacementValue()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void requiresPositiveDailyRate() {
        assertThatThrownBy(() -> new Pricing(BigDecimal.ZERO, WEEKEND, DEPOSIT, REPLACEMENT))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Pricing(NEGATIVE, WEEKEND, DEPOSIT, REPLACEMENT))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThatThrownBy(() -> new Pricing(DAILY, NEGATIVE, DEPOSIT, REPLACEMENT))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Pricing(DAILY, WEEKEND, NEGATIVE, REPLACEMENT))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Pricing(DAILY, WEEKEND, DEPOSIT, NEGATIVE))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
