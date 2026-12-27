package onl.tesseract.srp.economy.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    @Test
    void constructor_rejectsNullId() {
        AccountBalance balance = new AccountBalance(BigDecimal.ZERO);

        assertThrows(NullPointerException.class, () -> new Account(null, balance));
    }

    @Test
    void constructor_rejectsNullBalance() {
        AccountId id = new AccountId(UUID.randomUUID());

        assertThrows(NullPointerException.class, () -> new Account(id, null));
    }
}
