package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TalentTest {

    private static final TalentLevel ONE = new TalentLevel(1);
    private static final TalentLevel TWO = new TalentLevel(2);

    private static Talent.TalentBuilder talent(int maxLevel) {
        return Talent.builder()
                .name(new TalentName("MINEUR_TITANE_QUALITY_1"))
                .maxLevel(new TalentLevel(maxLevel))
                .bonus(Bonus.QUALITY)
                .parents(Set.of())
                .item(new Material("TITANE", new XPAmount(5)));
    }

    @Test
    void constructor_acceptsOnePriceAndOneValuePerLevel() {
        // when / then
        assertDoesNotThrow(() -> talent(2)
                .pricePerLevel(Map.of(ONE, new TalentPoints(1), TWO, new TalentPoints(2)))
                .values(Map.of(ONE, new TalentBonusValue(0.01), TWO, new TalentBonusValue(0.02)))
                .build());
    }

    @Test
    void constructor_rejectsPriceCountDifferentFromMaxLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> talent(2)
                .pricePerLevel(Map.of(ONE, new TalentPoints(1)))
                .values(Map.of(ONE, new TalentBonusValue(0.01), TWO, new TalentBonusValue(0.02)))
                .build());
    }

    @Test
    void constructor_rejectsValueCountDifferentFromMaxLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> talent(2)
                .pricePerLevel(Map.of(ONE, new TalentPoints(1), TWO, new TalentPoints(2)))
                .values(Map.of(ONE, new TalentBonusValue(0.01)))
                .build());
    }
}
