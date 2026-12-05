package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobPlayerProgressionServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");

    private static final Talent IRON_UNLOCK = new Talent(new TalentName("IRON_UNLOCK"), Bonus.UNLOCK, IRON, 1,
            List.of(TalentPoints.ONE), List.of(), Set.of());
    private static final Talent IRON_LOOT = new Talent(new TalentName("IRON_LOOT"), Bonus.LOOT_CHANCE, IRON, 2,
            List.of(new TalentPoints(2), new TalentPoints(3)), List.of(0.01, 0.02), Set.of(IRON_UNLOCK.name()));

    private JobPlayerProgressionRepository progressionRepository;
    private JobPlayerProgressionService service;

    @BeforeEach
    void setUp() {
        progressionRepository = mock(JobPlayerProgressionRepository.class);
        service = new JobPlayerProgressionService(progressionRepository);
    }

    private void storedProgression(int availablePoints, Map<TalentName, Integer> talentLevels) {
        when(progressionRepository.getPlayerJobProgression(PLAYER, JOB_NAME)).thenReturn(new PlayerJobProgression(
                PLAYER, JOB_NAME, JobLevel.FIRST, JobExperience.NONE, new TalentPoints(availablePoints), talentLevels));
    }

    @Test
    void isTalentAvailable_returnsTrueWhenParentsAreAcquired() {
        // given
        storedProgression(0, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertTrue(service.isTalentAvailable(PLAYER, JOB_NAME, IRON_LOOT));
    }

    @Test
    void isTalentAvailable_returnsFalseWhenParentIsMissing() {
        // given
        storedProgression(0, Map.of());

        // when / then
        assertFalse(service.isTalentAvailable(PLAYER, JOB_NAME, IRON_LOOT));
    }

    @Test
    void getTalentLevel_returnsStoredLevelOrZero() {
        // given
        storedProgression(0, Map.of(IRON_LOOT.name(), 2));

        // when / then
        assertEquals(2, service.getTalentLevel(PLAYER, JOB_NAME, IRON_LOOT.name()));
        assertEquals(0, service.getTalentLevel(PLAYER, JOB_NAME, IRON_UNLOCK.name()));
    }

    @Test
    void findNextTalentPrice_returnsPriceOfNextLevel() {
        // given
        storedProgression(0, Map.of(IRON_UNLOCK.name(), 1, IRON_LOOT.name(), 1));

        // when
        Optional<TalentPoints> price = service.findNextTalentPrice(PLAYER, JOB_NAME, IRON_LOOT);

        // then
        assertEquals(Optional.of(new TalentPoints(3)), price);
    }

    @Test
    void findNextTalentPrice_returnsEmptyAtMaxLevel() {
        // given
        storedProgression(0, Map.of(IRON_UNLOCK.name(), 1));

        // when
        Optional<TalentPoints> price = service.findNextTalentPrice(PLAYER, JOB_NAME, IRON_UNLOCK);

        // then
        assertTrue(price.isEmpty());
    }

    @Test
    void canPurchaseTalent_returnsTrueWhenPurchaseWouldSucceed() {
        // given
        storedProgression(2, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertTrue(service.canPurchaseTalent(PLAYER, JOB_NAME, IRON_LOOT));
    }

    @Test
    void canPurchaseTalent_returnsFalseWhenPointsAreMissing() {
        // given
        storedProgression(1, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertFalse(service.canPurchaseTalent(PLAYER, JOB_NAME, IRON_LOOT));
    }
}
