package onl.tesseract.srp.controller.hud;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElytraBoostGaugeLayoutTest {

    @ParameterizedTest
    @CsvSource({"0,1", "0,2", "187,2", "188,1"})
    void shifts_cancelOutSoTheTextStaysCentered(int textWidth, int digitCount) {
        ElytraBoostGaugeLayout layout = new ElytraBoostGaugeLayout(textWidth, digitCount);

        int netWidth = layout.shiftToGauge() + ElytraBoostGaugeLayout.GAUGE_ADVANCE
                + layout.shiftToCount() + ElytraBoostGaugeLayout.DIGIT_ADVANCE * digitCount
                + layout.shiftBackToText();

        assertEquals(0, netWidth);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4, 9})
    void chargingBoltShifts_reachItsHoleAndComeBackToTheGaugeEnd(int fullBolts) {
        ElytraBoostGaugeLayout layout = new ElytraBoostGaugeLayout(0, 2);

        int boltStart = ElytraBoostGaugeLayout.GAUGE_ADVANCE + layout.shiftToChargingBolt(fullBolts);
        int end = boltStart + ElytraBoostGaugeLayout.CHARGING_BOLT_ADVANCE + layout.shiftBackToGaugeEnd(fullBolts);

        assertEquals(73 - 8 * fullBolts, boltStart);
        assertEquals(ElytraBoostGaugeLayout.GAUGE_ADVANCE, end);
    }

    @Test
    void shiftToGauge_startsAtTheFoodBarFromTheScreenCenter() {
        assertEquals(10, new ElytraBoostGaugeLayout(0, 2).shiftToGauge());
        assertEquals(104, new ElytraBoostGaugeLayout(188, 2).shiftToGauge());
    }
}
