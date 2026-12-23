package onl.tesseract.srp.controller.hud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VanillaTextWidthCalculatorTest {

    private final VanillaTextWidthCalculator calculator = new VanillaTextWidthCalculator();

    @Test
    void calculateWidth_isZeroWithoutText() {
        assertEquals(0, calculator.calculateWidth(""));
    }

    @Test
    void calculateWidth_countsNarrowCharacters() {
        assertEquals(2 + 3 + 4 + 4 + 2 + 2, calculator.calculateWidth("ilt :|"));
    }

    @Test
    void calculateWidth_countsNegativeAltitude() {
        assertEquals(6 + 3 + 4 + 2 + 4 + 6 + 6 + 6, calculator.calculateWidth("Alt: -12"));
    }
}
