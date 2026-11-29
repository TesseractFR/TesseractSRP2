package onl.tesseract.srp.common.domain.model;

import org.junit.jupiter.api.Test;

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
}
