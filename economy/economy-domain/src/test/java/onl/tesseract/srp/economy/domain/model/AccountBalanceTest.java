package onl.tesseract.srp.economy.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountBalanceTest {

    @Test
    void constructor_acceptsNegativeValue() {
        BigDecimal value = new BigDecimal("-12.50");

        AccountBalance balance = new AccountBalance(value);

        assertEquals(value, balance.value());
    }

    @Test
    void constructor_rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new AccountBalance(null));
    }
}
