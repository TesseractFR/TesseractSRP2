package onl.tesseract.srp.economy.domain.model;

import onl.tesseract.srp.common.domain.model.MoneyValue;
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

    @Test
    void add_returnsIncreasedBalance() {
        AccountBalance balance = new AccountBalance(BigDecimal.valueOf(-10));

        assertEquals(new AccountBalance(BigDecimal.valueOf(20)), balance.add(MoneyValue.of(30)));
    }

    @Test
    void subtract_canReturnNegativeBalance() {
        AccountBalance balance = new AccountBalance(BigDecimal.valueOf(10));

        assertEquals(new AccountBalance(BigDecimal.valueOf(-20)), balance.subtract(MoneyValue.of(30)));
    }
}
