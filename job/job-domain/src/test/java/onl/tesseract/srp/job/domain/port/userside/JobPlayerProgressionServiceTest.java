package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobPlayerProgressionServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final TalentName IRON_UNLOCK = new TalentName("IRON_UNLOCK");
    private static final TalentName IRON_LOOT = new TalentName("IRON_LOOT");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");
    private static final Talent IRON_UNLOCK_TALENT = new Talent(IRON_UNLOCK, Bonus.LOOT_CHANCE, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.025), Set.of());
    private static final Talent IRON_LOOT_TALENT = new Talent(IRON_LOOT, Bonus.LOOT_CHANCE, IRON, 2,
            List.of(new TalentPoints(2), new TalentPoints(3)), List.of(0.01, 0.02), Set.of(IRON_UNLOCK));

    private JobPlayerProgressionRepository progressionRepository;
    private JobPlayerProgressionService service;

    @BeforeEach
    void setUp() {
        progressionRepository = mock(JobPlayerProgressionRepository.class);
        service = new JobPlayerProgressionService(progressionRepository);
    }

    private PlayerJobProgression storedProgression(Map<TalentName, Integer> talentLevels) {
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, JOB_NAME, new JobLevel(3),
                new JobExperience(40), new TalentPoints(2), talentLevels);
        when(progressionRepository.getPlayerJobProgression(PLAYER, JOB_NAME)).thenReturn(progression);
        return progression;
    }

    @Test
    void getProgression_returnsStoredProgression() {
        // given
        PlayerJobProgression stored = storedProgression(Map.of());

        // when
        PlayerJobProgression progression = service.getProgression(PLAYER, JOB_NAME);

        // then
        assertSame(stored, progression);
    }

    @Test
    void getTalentLevel_returnsStoredLevelOrZero() {
        // given
        storedProgression(Map.of(IRON_LOOT, 2));

        // when / then
        assertEquals(2, service.getTalentLevel(PLAYER, JOB_NAME, IRON_LOOT));
        assertEquals(0, service.getTalentLevel(PLAYER, JOB_NAME, IRON_UNLOCK));
    }

    @Test
    void isAvailable_isTrueOnlyOnceParentsAreAcquired() {
        // given
        storedProgression(Map.of());

        // when / then
        assertTrue(service.isAvailable(PLAYER, JOB_NAME, IRON_UNLOCK_TALENT));
        assertFalse(service.isAvailable(PLAYER, JOB_NAME, IRON_LOOT_TALENT));
    }

    @Test
    void getTalentCost_returnsPriceOfNextLevel() {
        // given
        storedProgression(Map.of(IRON_UNLOCK, 1, IRON_LOOT, 1));

        // when
        int cost = service.getTalentCost(PLAYER, JOB_NAME, IRON_LOOT_TALENT);

        // then
        assertEquals(3, cost);
    }

    @Test
    void getTalentCost_throwsAtMaxLevel() {
        // given
        storedProgression(Map.of(IRON_UNLOCK, 1));

        // when
        TalentMaxLevelReachedException exception = assertThrows(TalentMaxLevelReachedException.class,
                () -> service.getTalentCost(PLAYER, JOB_NAME, IRON_UNLOCK_TALENT));

        // then
        assertEquals(IRON_UNLOCK, exception.getTalentName());
        assertEquals(1, exception.getMaxLevel());
    }

    @Test
    void canBuyUpgrade_checksPrerequisitesMaxLevelAndPoints() {
        // given : 2 points disponibles
        storedProgression(Map.of(IRON_UNLOCK, 1));

        // when / then
        assertTrue(service.canBuyUpgrade(PLAYER, JOB_NAME, IRON_LOOT_TALENT));
        assertFalse(service.canBuyUpgrade(PLAYER, JOB_NAME, IRON_UNLOCK_TALENT));
    }

    @Test
    void canBuyUpgrade_isFalseWhenPrerequisiteIsMissing() {
        // given
        storedProgression(Map.of());

        // when / then
        assertFalse(service.canBuyUpgrade(PLAYER, JOB_NAME, IRON_LOOT_TALENT));
    }

    @Test
    void getAvailableTalentPoints_returnsStoredPoints() {
        // given
        storedProgression(Map.of());

        // when
        int points = service.getAvailableTalentPoints(PLAYER, JOB_NAME);

        // then
        assertEquals(2, points);
    }

    @Test
    void upgradeSkill_doesNothingYet() {
        // when
        boolean upgraded = service.upgradeSkill(PLAYER, IRON_UNLOCK_TALENT);

        // then
        assertFalse(upgraded);
    }
}
