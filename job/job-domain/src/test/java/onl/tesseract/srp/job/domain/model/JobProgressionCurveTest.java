package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobProgressionCurveTest {

    private static final JobLevel MAX_LEVEL = new JobLevel(4);

    private final JobProgressionCurve curve = new JobProgressionCurve(MAX_LEVEL, Map.of(
            new JobLevel(2), new JobExperience(100),
            new JobLevel(3), new JobExperience(250),
            new JobLevel(4), new JobExperience(400)));

    @Test
    void constructor_rejectsMissingLevel() {
        // given
        Map<JobLevel, JobExperience> experienceToReach = Map.of(
                new JobLevel(2), new JobExperience(100),
                new JobLevel(4), new JobExperience(400));

        // when / then
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> new JobProgressionCurve(MAX_LEVEL, experienceToReach));
        assertTrue(exception.getMessage().contains("niveau 3"));
    }

    @Test
    void constructor_rejectsZeroExperience() {
        // given
        Map<JobLevel, JobExperience> experienceToReach = Map.of(
                new JobLevel(2), new JobExperience(100),
                new JobLevel(3), JobExperience.NONE,
                new JobLevel(4), new JobExperience(400));

        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new JobProgressionCurve(MAX_LEVEL, experienceToReach));
    }

    @Test
    void constructor_rejectsFirstLevel() {
        // given
        Map<JobLevel, JobExperience> experienceToReach = new HashMap<>(curve.experienceToReach());
        experienceToReach.put(JobLevel.FIRST, new JobExperience(10));

        // when / then
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> new JobProgressionCurve(MAX_LEVEL, experienceToReach));
        assertTrue(exception.getMessage().contains("niveau 1 "));
    }

    @Test
    void constructor_rejectsLevelAboveMaxLevel() {
        // given
        Map<JobLevel, JobExperience> experienceToReach = new HashMap<>(curve.experienceToReach());
        experienceToReach.put(new JobLevel(5), new JobExperience(600));

        // when / then
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> new JobProgressionCurve(MAX_LEVEL, experienceToReach));
        assertTrue(exception.getMessage().contains("niveau 5 "));
    }

    @Test
    void constructor_acceptsMaxLevelOneWithoutExperience() {
        // when
        JobProgressionCurve singleLevelCurve = new JobProgressionCurve(JobLevel.FIRST, Map.of());

        // then
        assertTrue(singleLevelCurve.isMaxLevel(JobLevel.FIRST));
    }

    @Test
    void experienceToLevelUp_returnsExperienceToReachNextLevel() {
        // when / then
        assertEquals(new JobExperience(100), curve.experienceToLevelUp(JobLevel.FIRST));
        assertEquals(new JobExperience(250), curve.experienceToLevelUp(new JobLevel(2)));
        assertEquals(new JobExperience(400), curve.experienceToLevelUp(new JobLevel(3)));
    }

    @Test
    void experienceToLevelUp_rejectsMaxLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> curve.experienceToLevelUp(MAX_LEVEL));
    }

    @Test
    void isMaxLevel_isTrueFromMaxLevelOnwards() {
        // when / then
        assertFalse(curve.isMaxLevel(new JobLevel(3)));
        assertTrue(curve.isMaxLevel(MAX_LEVEL));
        assertTrue(curve.isMaxLevel(new JobLevel(5)));
    }
}
