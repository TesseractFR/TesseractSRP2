package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobTest {

    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Job.JobDisplayName DISPLAY_NAME = new Job.JobDisplayName("Mineur");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");
    private static final Material STONE = new Material("NODULE_SILICEUX");
    private static final JobItem IRON_ITEM = new JobItem(IRON, new JobExperience(1));
    private static final JobItem STONE_ITEM = new JobItem(STONE, new JobExperience(1));
    private static final Sources NO_SOURCE = new Sources(Map.of());
    private static final Talent IRON_UNLOCK = talent("IRON_UNLOCK", Bonus.LOOT_CHANCE, IRON);
    private static final Talent STONE_UNLOCK = talent("STONE_UNLOCK", Bonus.LOOT_CHANCE, STONE);

    private static Talent talent(String name, Bonus bonus, Material item, String... parents) {
        Set<TalentName> parentNames = Arrays.stream(parents).map(TalentName::new).collect(Collectors.toSet());
        return new Talent(new TalentName(name), bonus, item, 1, List.of(TalentPoints.ONE), List.of(0.01), parentNames);
    }

    private static Job job(List<JobItem> items, Talents talents, Sources sources) {
        return new Job(JOB_NAME, DISPLAY_NAME, items, talents, sources);
    }

    /** Métier qui récolte le fer et la pierre, chacun débloqué par un talent sans parent, plus les talents donnés. */
    private static Job job(Talent... otherTalents) {
        List<Talent> talents = new ArrayList<>(List.of(IRON_UNLOCK, STONE_UNLOCK));
        talents.addAll(List.of(otherTalents));
        return job(List.of(IRON_ITEM, STONE_ITEM), Talents.of(talents), NO_SOURCE);
    }

    @Test
    void constructor_acceptsConsistentJob() {
        // given
        Talents talents = Talents.of(List.of(
                IRON_UNLOCK,
                talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "IRON_UNLOCK"),
                talent("IRON_QUALITY", Bonus.QUALITY, IRON, "IRON_UNLOCK", "IRON_LOOT"),
                STONE_UNLOCK));
        Sources sources = new Sources(Map.of(new Source(new Material("IRON_ORE"), SourceType.BLOCK), List.of(IRON)));

        // when
        Job job = job(List.of(IRON_ITEM, STONE_ITEM), talents, sources);

        // then
        assertEquals(JOB_NAME, job.jobName());
        assertEquals(DISPLAY_NAME, job.jobDisplayName());
        assertEquals(talents, job.talents());
        assertEquals(sources, job.sources());
    }

    @Test
    void constructor_copiesItems() {
        // given
        List<JobItem> items = new ArrayList<>(List.of(IRON_ITEM));
        Job job = job(items, Talents.of(List.of(IRON_UNLOCK)), NO_SOURCE);

        // when
        items.add(STONE_ITEM);

        // then
        assertEquals(List.of(IRON_ITEM), job.items());
    }

    @Test
    void constructor_rejectsItemDeclaredTwice() {
        // given
        JobItem otherIron = new JobItem(IRON, new JobExperience(3));

        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> job(List.of(IRON_ITEM, otherIron), Talents.of(List.of(IRON_UNLOCK)), NO_SOURCE));
    }

    @Test
    void constructor_rejectsTalentOnUndeclaredItem() {
        // given
        Talent talent = talent("TITANE_LOOT", Bonus.LOOT_CHANCE, new Material("TITANE"));

        // when / then
        InvalidJobConfigurationException exception =
                assertThrows(InvalidJobConfigurationException.class, () -> job(talent));
        assertTrue(exception.getMessage().contains("TITANE"));
    }

    @Test
    void constructor_rejectsSourceGivingUndeclaredItem() {
        // given
        Sources sources = new Sources(Map.of(new Source(new Material("IRON_ORE"), SourceType.BLOCK),
                List.of(new Material("TITANE"))));

        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> job(List.of(IRON_ITEM), Talents.of(List.of(IRON_UNLOCK)), sources));
    }

    @Test
    void constructor_rejectsItemWithoutLootChanceTalent() {
        // given
        Talents talents = Talents.of(List.of(IRON_UNLOCK, talent("STONE_QUALITY", Bonus.QUALITY, STONE)));

        // when
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> job(List.of(IRON_ITEM, STONE_ITEM), talents, NO_SOURCE));

        // then
        assertTrue(exception.getMessage().contains(STONE.value()));
        assertFalse(exception.getMessage().contains(IRON.value()));
    }

    @Test
    void constructor_acceptsSeveralLootChanceTalentsOnSameItem() {
        // when
        Job job = job(talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "IRON_UNLOCK"));

        // then
        assertEquals(2, job.talents().findAllByItemAndBonus(IRON, Bonus.LOOT_CHANCE).size());
    }

    @Test
    void constructor_rejectsUnknownParent() {
        // when / then
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> job(talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "UNKNOWN")));
        assertTrue(exception.getMessage().contains("UNKNOWN"));
    }

    @Test
    void constructor_rejectsTalentThatIsItsOwnParent() {
        // when / then
        InvalidJobConfigurationException exception = assertThrows(InvalidJobConfigurationException.class,
                () -> job(talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "IRON_LOOT")));
        assertTrue(exception.getMessage().contains("IRON_LOOT"));
    }

    @Test
    void constructor_rejectsTalentsThatOnlyDependOnEachOther() {
        // given
        Talent first = talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "IRON_XP");
        Talent second = talent("IRON_QUALITY", Bonus.QUALITY, IRON, "IRON_LOOT");
        Talent third = talent("IRON_XP", Bonus.XP, IRON, "IRON_QUALITY");

        // when
        InvalidJobConfigurationException exception =
                assertThrows(InvalidJobConfigurationException.class, () -> job(first, second, third));

        // then
        assertTrue(exception.getMessage().contains("IRON_LOOT"));
        assertTrue(exception.getMessage().contains("IRON_QUALITY"));
        assertTrue(exception.getMessage().contains("IRON_XP"));
        assertFalse(exception.getMessage().contains("IRON_UNLOCK"));
    }

    @Test
    void constructor_acceptsTalentsThatAreParentsOfEachOtherWhenOneIsReachable() {
        // given : chacun des deux talents peut ouvrir l'autre, et le premier est aussi ouvert par la racine
        Talent first = talent("IRON_LOOT", Bonus.LOOT_CHANCE, IRON, "IRON_UNLOCK", "IRON_QUALITY");
        Talent second = talent("IRON_QUALITY", Bonus.QUALITY, IRON, "IRON_LOOT");

        // when
        Job job = job(first, second);

        // then
        assertEquals(4, job.talents().findAll().size());
    }

    @Test
    void findItem_returnsDeclaredItem() {
        // when / then
        assertEquals(Optional.of(STONE_ITEM), job().findItem(STONE));
    }

    @Test
    void findItem_isEmptyForUndeclaredItem() {
        // when / then
        assertEquals(Optional.empty(), job().findItem(new Material("TITANE")));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void jobDisplayName_rejectsBlankValue(String value) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new Job.JobDisplayName(value));
    }
}
