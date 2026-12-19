package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobPlayerProgressionServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final JobName MINER = new JobName("mineur");
    private static final TalentName UNLOCK = new TalentName("MINEUR_TITANE_UNLOCK");

    private JobPlayerProgressionRepository jobPlayerProgressionRepository;

    private JobPlayerProgressionService service;

    @BeforeEach
    void setUp() {
        jobPlayerProgressionRepository = mock(JobPlayerProgressionRepository.class);
        service = new JobPlayerProgressionService(jobPlayerProgressionRepository);
    }

    private static Talent talent(Set<TalentName> parents) {
        return Talent.builder()
                .name(parents.isEmpty() ? UNLOCK : new TalentName("MINEUR_TITANE_QUALITY_1"))
                .maxLevel(new TalentLevel(1))
                .bonus(Bonus.LOOT_CHANCE)
                .parents(parents)
                .pricePerLevel(Map.of(new TalentLevel(1), new TalentPoints(1)))
                .item(new Material("TITANE", new XPAmount(5)))
                .values(Map.of(new TalentLevel(1), new TalentBonusValue(0.025)))
                .build();
    }

    @Test
    void buyTalentLevel_savesProgressionWithSpentPoints() {
        // given
        when(jobPlayerProgressionRepository.findById(new PlayerJobProgressionId(PLAYER, MINER)))
                .thenReturn(Optional.of(new PlayerJobProgression(PLAYER, MINER)));

        // when
        service.buyTalentLevel(PLAYER, MINER, talent(Set.of()));

        // then
        ArgumentCaptor<PlayerJobProgression> saved = ArgumentCaptor.forClass(PlayerJobProgression.class);
        verify(jobPlayerProgressionRepository).save(saved.capture());
        assertEquals(new TalentLevel(1), saved.getValue().getTalentLevel(UNLOCK));
        assertEquals(new TalentPoints(0), saved.getValue().getAvailableTalentPoints());
    }

    @Test
    void buyTalentLevel_savesNothingWhenRefused() {
        // given
        when(jobPlayerProgressionRepository.findById(new PlayerJobProgressionId(PLAYER, MINER)))
                .thenReturn(Optional.of(new PlayerJobProgression(PLAYER, MINER)));

        // when / then
        assertThrows(TalentNotAccessibleException.class,
                () -> service.buyTalentLevel(PLAYER, MINER, talent(Set.of(UNLOCK))));
        verify(jobPlayerProgressionRepository, never()).save(any());
    }

    @Test
    void resetTalents_savesProgressionWithoutTalentsAndWithRefundedPoints() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);
        progression.buyTalentLevel(talent(Set.of()));
        when(jobPlayerProgressionRepository.findById(new PlayerJobProgressionId(PLAYER, MINER)))
                .thenReturn(Optional.of(progression));

        // when
        service.resetTalents(PLAYER, MINER);

        // then
        ArgumentCaptor<PlayerJobProgression> saved = ArgumentCaptor.forClass(PlayerJobProgression.class);
        verify(jobPlayerProgressionRepository).save(saved.capture());
        assertEquals(TalentLevel.ZERO, saved.getValue().getTalentLevel(UNLOCK));
        assertEquals(new TalentPoints(1), saved.getValue().getAvailableTalentPoints());
    }
}
