package onl.tesseract.srp.job.domain.model.progression;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobExperienceProgressTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final JobName MINER = new JobName("mineur");
    /** Niveau 2 à 100 XP, niveau 3 (maximal) à 200 XP de plus. */
    private static final ExperienceCurve CURVE = new ExperienceCurve(List.of(new XPAmount(100), new XPAmount(200)));

    private static PlayerJobProgression progression(int level, int experience) {
        return new PlayerJobProgression(PLAYER, MINER, new JobLevel(level), new XPAmount(experience),
                TalentPoints.STARTING, Map.of());
    }

    @Test
    void of_givesCostOfNextLevelAsRequiredExperience() {
        // when
        JobExperienceProgress progress = JobExperienceProgress.of(progression(2, 40), CURVE);

        // then
        assertEquals(new JobLevel(2), progress.level());
        assertEquals(new XPAmount(40), progress.experience());
        assertEquals(new XPAmount(200), progress.requiredExperience());
        assertFalse(progress.maxLevel());
    }

    @Test
    void of_marksMaxLevelWithoutRequiredExperience() {
        // when
        JobExperienceProgress progress = JobExperienceProgress.of(progression(3, 0), CURVE);

        // then
        assertEquals(new JobLevel(3), progress.level());
        assertEquals(XPAmount.ZERO, progress.requiredExperience());
        assertTrue(progress.maxLevel());
    }
}
