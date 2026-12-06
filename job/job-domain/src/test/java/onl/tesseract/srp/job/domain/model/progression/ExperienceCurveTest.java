package onl.tesseract.srp.job.domain.model.progression;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExperienceCurveTest {

    private static final ExperienceCurve CURVE = new ExperienceCurve(List.of(new XPAmount(100), new XPAmount(250)));

    @Test
    void constructor_rejectsEmptyCurve() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ExperienceCurve(List.of()));
    }

    @Test
    void constructor_rejectsZeroCost() {
        // when / then
        assertThrows(IllegalArgumentException.class,
                () -> new ExperienceCurve(List.of(new XPAmount(100), XPAmount.ZERO)));
    }

    @Test
    void getMaxLevel_isNumberOfCostsPlusOne() {
        // when / then
        assertEquals(new JobLevel(3), CURVE.getMaxLevel());
    }

    @Test
    void isMaxLevel_returnsTrueOnlyAtMaxLevel() {
        // when / then
        assertFalse(CURVE.isMaxLevel(new JobLevel(2)));
        assertTrue(CURVE.isMaxLevel(new JobLevel(3)));
    }

    @Test
    void getCostToReach_returnsCostOfThatLevel() {
        // when / then
        assertEquals(new XPAmount(100), CURVE.getCostToReach(new JobLevel(2)));
        assertEquals(new XPAmount(250), CURVE.getCostToReach(new JobLevel(3)));
    }

    @Test
    void getCostToReach_throwsOutsideCurve() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> CURVE.getCostToReach(JobLevel.START));
        assertThrows(IllegalArgumentException.class, () -> CURVE.getCostToReach(new JobLevel(4)));
    }
}
