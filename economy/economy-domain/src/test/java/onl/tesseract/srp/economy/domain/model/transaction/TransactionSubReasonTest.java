package onl.tesseract.srp.economy.domain.model.transaction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionSubReasonTest {

    @Test
    void constructor_rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new TransactionSubReason(" "));
    }

    @Test
    void constructor_rejectsNullValue() {
        assertThrows(NullPointerException.class, () -> new TransactionSubReason(null));
    }
}
