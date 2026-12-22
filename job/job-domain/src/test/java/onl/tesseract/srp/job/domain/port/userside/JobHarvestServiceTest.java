package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Products;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobRewardPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobHarvestServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final JobName MINER = new JobName("mineur");
    private static final JobName SMITH = new JobName("forgeron");
    private static final Material TITANIUM = new Material("TITANE", new XPAmount(10));
    private static final Material IRON_DUST = new Material("POUSSIERE_DE_FER", new XPAmount(4));
    private static final Material IRON_SCRAP = new Material("FERRAILLE", new XPAmount(7));
    private static final Source IRON_ORE = new Source(new SourceName("IRON_ORE"), SourceType.BLOCK);
    private static final Coordinate COORDINATE = new Coordinate(1.5, 64, 2.5, new ChunkCoord(0, 0, "anterra"));

    private Job miner;
    private JobCatalogService jobCatalogService;
    private JobTalentBonusService jobTalentBonusService;
    private JobRewardPort jobRewardPort;
    private JobExperienceService jobExperienceService;
    private Random random;
    private JobHarvestService service;

    @BeforeEach
    void setUp() {
        miner = Job.builder()
                .jobName(MINER)
                .jobDisplayName(new Job.JobDisplayName("Mineur"))
                .icon(new MaterialName("STONE"))
                .talents(new Talents())
                .sources(new Sources(Map.of(IRON_ORE, List.of(TITANIUM, IRON_DUST))))
                .products(new Products(Set.of(TITANIUM, IRON_DUST)))
                .build();
        jobCatalogService = mock(JobCatalogService.class);
        when(jobCatalogService.findJobsBySource(IRON_ORE)).thenReturn(List.of(miner));
        jobTalentBonusService = mock(JobTalentBonusService.class);
        when(jobTalentBonusService.getBonusValue(eq(MINER), eq(PLAYER), any(), any())).thenReturn(TalentBonusValue.ZERO);
        jobRewardPort = mock(JobRewardPort.class);
        jobExperienceService = mock(JobExperienceService.class);
        random = mock(Random.class);
        // par défaut, un tirage à 0,5 : le butin certain tombe, la qualité reste médiocre
        when(random.nextDouble()).thenReturn(0.5);
        service = new JobHarvestService(jobCatalogService, jobTalentBonusService, jobRewardPort, jobExperienceService,
                random);
    }

    private void givenBonus(Material item, Bonus bonus, double value) {
        when(jobTalentBonusService.getBonusValue(MINER, PLAYER, item, bonus)).thenReturn(new TalentBonusValue(value));
    }

    @Test
    void process_givesNothingAndNoExperienceWhenItemIsLocked() {
        // when
        service.process(PLAYER, IRON_ORE, COORDINATE);

        // then
        verify(jobRewardPort, never()).dropItem(any(), any(), any());
        verify(jobExperienceService, never()).gainExperience(any(), any(), any());
    }

    @Test
    void process_dropsItemAndGivesItsFixedExperience() {
        // given
        givenBonus(TITANIUM, Bonus.LOOT_CHANCE, 1.0);

        // when
        service.process(PLAYER, IRON_ORE, COORDINATE);

        // then
        verify(jobRewardPort).dropItem(TITANIUM, Quality.POOR, COORDINATE);
        verify(jobExperienceService).gainExperience(PLAYER, MINER, new XPAmount(10));
    }

    @Test
    void process_appliesExperienceBonusAsMultiplier() {
        // given
        givenBonus(TITANIUM, Bonus.LOOT_CHANCE, 1.0);
        givenBonus(TITANIUM, Bonus.XP, 0.15);

        // when
        service.process(PLAYER, IRON_ORE, COORDINATE);

        // then
        verify(jobExperienceService).gainExperience(PLAYER, MINER, new XPAmount(12));
    }

    @Test
    void process_addsExperienceOfEachDroppedItemInOneGain() {
        // given
        givenBonus(TITANIUM, Bonus.LOOT_CHANCE, 1.0);
        givenBonus(IRON_DUST, Bonus.LOOT_CHANCE, 1.0);

        // when
        service.process(PLAYER, IRON_ORE, COORDINATE);

        // then
        verify(jobExperienceService).gainExperience(PLAYER, MINER, new XPAmount(14));
    }

    @Test
    void process_drawsLootOfEachJobSharingTheSource() {
        // given : le forgeron exploite aussi le minerai de fer
        Job smith = Job.builder()
                .jobName(SMITH)
                .jobDisplayName(new Job.JobDisplayName("Forgeron"))
                .icon(new MaterialName("STONE"))
                .talents(new Talents())
                .sources(new Sources(Map.of(IRON_ORE, List.of(IRON_SCRAP))))
                .products(new Products(Set.of(IRON_SCRAP)))
                .build();
        when(jobCatalogService.findJobsBySource(IRON_ORE)).thenReturn(List.of(miner, smith));
        givenBonus(TITANIUM, Bonus.LOOT_CHANCE, 1.0);
        when(jobTalentBonusService.getBonusValue(eq(SMITH), eq(PLAYER), any(), any())).thenReturn(TalentBonusValue.ZERO);
        when(jobTalentBonusService.getBonusValue(SMITH, PLAYER, IRON_SCRAP, Bonus.LOOT_CHANCE))
                .thenReturn(new TalentBonusValue(1.0));

        // when
        service.process(PLAYER, IRON_ORE, COORDINATE);

        // then : chaque métier donne son butin et gagne sa propre XP
        verify(jobRewardPort).dropItem(TITANIUM, Quality.POOR, COORDINATE);
        verify(jobRewardPort).dropItem(IRON_SCRAP, Quality.POOR, COORDINATE);
        verify(jobExperienceService).gainExperience(PLAYER, MINER, new XPAmount(10));
        verify(jobExperienceService).gainExperience(PLAYER, SMITH, new XPAmount(7));
    }

    @Test
    void process_givesNothingOutsideResourceWorld() {
        // given
        givenBonus(TITANIUM, Bonus.LOOT_CHANCE, 1.0);

        // when
        service.process(PLAYER, IRON_ORE, new Coordinate(1.5, 64, 2.5, new ChunkCoord(0, 0, "elysea")));

        // then
        verify(jobRewardPort, never()).dropItem(any(), any(), any());
        verify(jobExperienceService, never()).gainExperience(any(), any(), any());
    }

    @Test
    void process_ignoresUnknownSource() {
        // when
        service.process(PLAYER, new Source(new SourceName("STONE"), SourceType.BLOCK), COORDINATE);

        // then
        verify(jobRewardPort, never()).dropItem(any(), any(), any());
        verify(jobExperienceService, never()).gainExperience(any(), any(), any());
    }

    @Test
    void getQuality_staysPoorWhenFirstDrawMissesBaseChance() {
        // given
        when(random.nextDouble()).thenReturn(0.05);

        // when / then
        assertEquals(Quality.POOR, service.getQuality(TalentBonusValue.ZERO));
    }

    @Test
    void getQuality_risesWithBaseChanceWithoutTalent() {
        // given : le premier tirage passe sous les 5 % de base, le second échoue
        when(random.nextDouble()).thenReturn(0.04, 0.5);

        // when / then
        assertEquals(Quality.NORMAL, service.getQuality(TalentBonusValue.ZERO));
    }

    @Test
    void getQuality_addsQualityBonusToBaseChance() {
        // given : 0,12 échoue avec 5 % seuls, réussit avec 5 % + 10 %
        when(random.nextDouble()).thenReturn(0.12, 0.12, 0.5);

        // when / then
        assertEquals(Quality.GOOD, service.getQuality(new TalentBonusValue(0.10)));
    }

    @Test
    void getQuality_stopsAtExceptional() {
        // given
        when(random.nextDouble()).thenReturn(0.0);

        // when / then
        assertEquals(Quality.EXCEPTIONAL, service.getQuality(TalentBonusValue.ZERO));
    }
}
