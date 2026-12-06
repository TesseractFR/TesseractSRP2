package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobItem;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentLockedException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotFoundException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JobTalentPurchaseServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");

    private static final Talent IRON_UNLOCK = new Talent(new TalentName("IRON_UNLOCK"), Bonus.LOOT_CHANCE, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.025), Set.of());
    private static final Talent IRON_LOOT = new Talent(new TalentName("IRON_LOOT"), Bonus.LOOT_CHANCE, IRON, 2,
            List.of(new TalentPoints(2), new TalentPoints(3)), List.of(0.01, 0.02), Set.of(IRON_UNLOCK.name()));
    private static final Job JOB = new Job(JOB_NAME, new Job.JobDisplayName("Mineur"),
            List.of(new JobItem(IRON, new JobExperience(1))),
            Talents.of(List.of(IRON_UNLOCK, IRON_LOOT)), new Sources(Map.of()));

    private JobPlayerProgressionRepository progressionRepository;
    private JobTalentPurchaseService service;

    @BeforeEach
    void setUp() {
        JobRepository jobRepository = mock(JobRepository.class);
        when(jobRepository.findAll()).thenReturn(List.of(JOB));
        progressionRepository = mock(JobPlayerProgressionRepository.class);
        service = new JobTalentPurchaseService(new JobCatalogService(jobRepository), progressionRepository);
    }

    private PlayerJobProgression storedProgression(int availablePoints, Map<TalentName, Integer> talentLevels) {
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, JOB_NAME, JobLevel.FIRST,
                JobExperience.NONE, new TalentPoints(availablePoints), talentLevels);
        when(progressionRepository.getPlayerJobProgression(PLAYER, JOB_NAME)).thenReturn(progression);
        return progression;
    }

    private void verifyNothingSaved() {
        verify(progressionRepository, never()).save(any());
    }

    @Test
    void purchaseTalent_debitsPriceAndSavesProgression() {
        // given
        PlayerJobProgression progression = storedProgression(5, Map.of(IRON_UNLOCK.name(), 1));

        // when
        service.purchaseTalent(PLAYER, JOB_NAME, IRON_LOOT.name());

        // then
        assertEquals(new TalentPoints(3), progression.getAvailableTalentPoints());
        assertEquals(1, progression.getTalentLevel(IRON_LOOT.name()));
        verify(progressionRepository).save(progression);
    }

    @Test
    void purchaseTalent_throwsWhenJobIsUnknown() {
        // given
        JobName unknownJob = new JobName("boulanger");

        // when
        JobNotFoundException exception = assertThrows(JobNotFoundException.class,
                () -> service.purchaseTalent(PLAYER, unknownJob, IRON_UNLOCK.name()));

        // then
        assertEquals(unknownJob, exception.getJobName());
        verifyNoInteractions(progressionRepository);
    }

    @Test
    void purchaseTalent_throwsWhenTalentIsUnknown() {
        // given
        TalentName unknownTalent = new TalentName("GOLD_UNLOCK");

        // when
        TalentNotFoundException exception = assertThrows(TalentNotFoundException.class,
                () -> service.purchaseTalent(PLAYER, JOB_NAME, unknownTalent));

        // then
        assertEquals(JOB_NAME, exception.getJobName());
        assertEquals(unknownTalent, exception.getTalentName());
        verifyNoInteractions(progressionRepository);
    }

    @Test
    void purchaseTalent_throwsWithoutSavingWhenParentTalentIsMissing() {
        // given
        PlayerJobProgression progression = storedProgression(5, Map.of());

        // when / then
        assertThrows(TalentLockedException.class, () -> service.purchaseTalent(PLAYER, JOB_NAME, IRON_LOOT.name()));
        assertEquals(new TalentPoints(5), progression.getAvailableTalentPoints());
        verifyNothingSaved();
    }

    @Test
    void purchaseTalent_throwsWithoutSavingWhenTalentIsAtMaxLevel() {
        // given
        storedProgression(5, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertThrows(TalentMaxLevelReachedException.class,
                () -> service.purchaseTalent(PLAYER, JOB_NAME, IRON_UNLOCK.name()));
        verifyNothingSaved();
    }

    @Test
    void purchaseTalent_throwsWithoutSavingWhenPlayerHasNotEnoughPoints() {
        // given
        storedProgression(1, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertThrows(NotEnoughTalentPointsException.class,
                () -> service.purchaseTalent(PLAYER, JOB_NAME, IRON_LOOT.name()));
        verifyNothingSaved();
    }
}
