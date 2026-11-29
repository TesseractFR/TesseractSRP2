package onl.tesseract.srp.common.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyValueTest {

    @Test
    void constructor_acceptsZero() {
        assertEquals(0, new MoneyValue(BigDecimal.ZERO).value().signum());
    }

    @Test
    void constructor_rejectsNegativeValue() {
        BigDecimal negative = BigDecimal.valueOf(-1);
        assertThrows(IllegalArgumentException.class, () -> new MoneyValue(negative));
    }

    @Test
    void constructor_rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new MoneyValue(null));
    }

    @Test
    void multiply_byZeroReturnsZero() {
        assertEquals(0, MoneyValue.of(5).multiply(MoneyValue.of(0)).value().signum());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.5", "-100"})
    void constructor_rejectsAnyNegativeAmount(String amount) {
        // given
        BigDecimal value = new BigDecimal(amount);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new MoneyValue(value));
    }

    @Test
    void of_createsValueFromInteger() {
        // given
        int amount = 25;

        // when
        MoneyValue moneyValue = MoneyValue.of(amount);

        // then
        assertEquals(0, BigDecimal.valueOf(25).compareTo(moneyValue.value()));
    }

    @Test
    void multiply_returnsProductOfBothValues() {
        // given
        MoneyValue price = MoneyValue.of(12);
        MoneyValue quantity = MoneyValue.of(3);

        // when
        MoneyValue total = price.multiply(quantity);

        // then
        assertEquals(0, BigDecimal.valueOf(36).compareTo(total.value()));
    }
}
