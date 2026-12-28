package onl.tesseract.srp.economy.domain.model.transaction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionReasonTest {

    @Test
    void constructor_rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new TransactionReason(" "));
    }

    @Test
    void constructor_rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new TransactionReason(null));
    }
}
