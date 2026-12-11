package onl.tesseract.srp.job.domain.model.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void multiply_appliesMultiplier() {
        assertEquals(new XPAmount(15), new XPAmount(10).multiply(1.5));
    }

    @Test
    void multiply_roundsToNearestInteger() {
        assertEquals(new XPAmount(13), new XPAmount(10).multiply(1.25));
        assertEquals(new XPAmount(12), new XPAmount(10).multiply(1.24));
    }

    @Test
    void multiply_zeroMultiplierGivesZero() {
        assertTrue(new XPAmount(10).multiply(0).isZero());
    }

    @Test
    void multiply_throwsForNegativeMultiplier() {
        XPAmount amount = new XPAmount(10);
        assertThrows(IllegalArgumentException.class, () -> amount.multiply(-0.5));
    }
}
