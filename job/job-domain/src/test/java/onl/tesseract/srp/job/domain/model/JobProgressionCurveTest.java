package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobProgressionCurveTest {

    private final JobProgressionCurve curve = new JobProgressionCurve(new JobExperience(100), new JobLevel(50));

    @Test
    void constructor_rejectsZeroExperiencePerLevel() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new JobProgressionCurve(JobExperience.NONE, new JobLevel(50)));
    }

    @Test
    void experienceToLevelUp_isExperiencePerLevelTimesCurrentLevel() {
        // when / then
        assertEquals(new JobExperience(100), curve.experienceToLevelUp(JobLevel.FIRST));
        assertEquals(new JobExperience(700), curve.experienceToLevelUp(new JobLevel(7)));
    }

    @Test
    void isMaxLevel_isTrueFromMaxLevelOnwards() {
        // when / then
        assertFalse(curve.isMaxLevel(new JobLevel(49)));
        assertTrue(curve.isMaxLevel(new JobLevel(50)));
        assertTrue(curve.isMaxLevel(new JobLevel(51)));
    }
}
