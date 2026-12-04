package onl.tesseract.srp.commission.domain.model.commission;

import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuantityRateTest {

    @Test
    void applyTo_roundsToTheNearestUnitWithAMinimumOfOne() {
        // given
        QuantityRate quarter = new QuantityRate(0.25);

        // when / then
        assertEquals(new ItemQuantity(150), quarter.applyTo(new ItemQuantity(600)));
        assertEquals(new ItemQuantity(1), quarter.applyTo(new ItemQuantity(1)));
    }

    @Test
    void constructor_throwsWhenTheRateIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new QuantityRate(0));
    }

    @Test
    void applyTo_throwsWhenTheQuantityIsNotPositive() {
        // given
        ItemQuantity noItem = new ItemQuantity(0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> QuantityRate.NEUTRAL.applyTo(noItem));
    }
}
