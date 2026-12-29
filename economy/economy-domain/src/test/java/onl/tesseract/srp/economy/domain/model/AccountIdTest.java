package onl.tesseract.srp.economy.domain.model;

import onl.tesseract.srp.common.domain.model.AccountId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountIdTest {

    @Test
    void constructor_rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new AccountId(null));
    }
}
