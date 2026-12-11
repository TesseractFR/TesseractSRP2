package onl.tesseract.srp.job.domain.model.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XPAmountTest {

    @Test
    void isZero_trueForZeroAmount() {
        assertTrue(XPAmount.ZERO.isZero());
    }

    @Test
    void isZero_falseForPositiveAmount() {
        assertFalse(new XPAmount(1).isZero());
    }
}
