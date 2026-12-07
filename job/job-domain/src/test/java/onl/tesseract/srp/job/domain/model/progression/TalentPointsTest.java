package onl.tesseract.srp.job.domain.model.progression;

import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TalentPointsTest {

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentPoints(-1));
    }

    @Test
    void spend_removesPrice() {
        // when / then
        assertEquals(new TalentPoints(1), new TalentPoints(3).spend(new TalentPoints(2)));
    }

    @Test
    void spend_throwsWhenPriceExceedsPoints() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentPoints(1).spend(new TalentPoints(2)));
    }

    @Test
    void earn_rejectsNegativeAmount() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentPoints(1).earn(-1));
    }

    @Test
    void totalAt_isOneAtStartPlusOnePerLevel() {
        // when / then
        assertEquals(new TalentPoints(1), TalentPoints.totalAt(JobLevel.START));
        assertEquals(new TalentPoints(10), TalentPoints.totalAt(new JobLevel(10)));
    }
}
