package onl.tesseract.srp.controller.hud;

import net.kyori.adventure.text.format.TextColor;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElytraBoostGaugeFillTest {

    @ParameterizedTest
    @CsvSource({
            "0,50,0,0,0",
            "-1,50,0,0,0",
            "23,50,0,4,0.6",
            "24,50,0.9,4,0.98",
            "49,50,1,9,1",
            "50,50,0,10,0",
            "55,50,0,10,0",
            "2,5,0.5,5,0",
            "4,5,0.25,8,0.5",
            "0,5,-3,0,0"
    })
    void of_countsFullBoltsAndTheProgressOfTheNextOne(int charges, int maxCharges, double rechargeProgress,
                                                      int expectedFullBolts, double expectedProgress) {
        ElytraBoostGaugeFill fill = ElytraBoostGaugeFill.of(new ElytraHudState(true, charges, maxCharges, rechargeProgress, false));

        assertEquals(expectedFullBolts, fill.fullBolts());
        assertEquals(expectedProgress, fill.chargingProgress(), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({"0,255,90,80", "0.5,255,225,90", "1,140,255,130"})
    void chargingColor_goesFromRedToYellowToGreen(double progress, int red, int green, int blue) {
        assertEquals(TextColor.color(red, green, blue), new ElytraBoostGaugeFill(3, progress).chargingColor());
    }
}
