package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TalentsTest {

    private static final Material IRON = new Material("POUSSIERE_DE_FER");
    private static final Material STONE = new Material("NODULE_SILICEUX");

    private static final Talent IRON_UNLOCK = new Talent(new TalentName("IRON_UNLOCK"), Bonus.UNLOCK, IRON, 1,
            List.of(TalentPoints.ONE), List.of(), Set.of());
    private static final Talent IRON_LOOT = new Talent(new TalentName("IRON_LOOT"), Bonus.LOOT_CHANCE, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.01), Set.of());
    private static final Talent STONE_LOOT = new Talent(new TalentName("STONE_LOOT"), Bonus.LOOT_CHANCE, STONE, 1,
            List.of(TalentPoints.ONE), List.of(0.01), Set.of());

    private final Talents talents = Talents.of(List.of(IRON_UNLOCK, IRON_LOOT, STONE_LOOT));

    @Test
    void constructor_rejectsTalentStoredUnderAnotherName() {
        // given
        Map<TalentName, Talent> talentsByName = Map.of(new TalentName("OTHER"), IRON_LOOT);

        // when / then
        assertThrows(InvalidJobConfigurationException.class, () -> new Talents(talentsByName));
    }

    @Test
    void constructor_copiesMap() {
        // given
        Map<TalentName, Talent> talentsByName = new HashMap<>(Map.of(IRON_LOOT.name(), IRON_LOOT));
        Talents copy = new Talents(talentsByName);

        // when
        talentsByName.put(STONE_LOOT.name(), STONE_LOOT);

        // then
        assertEquals(1, copy.value().size());
    }

    @Test
    void of_rejectsDuplicateTalentName() {
        // given
        Talent duplicate = new Talent(IRON_LOOT.name(), Bonus.QUALITY, IRON, 1, List.of(TalentPoints.ONE),
                List.of(0.02), Set.of());

        // when / then
        assertThrows(InvalidJobConfigurationException.class, () -> Talents.of(List.of(IRON_LOOT, duplicate)));
    }

    @Test
    void findByName_returnsTalent() {
        // when / then
        assertEquals(Optional.of(IRON_LOOT), talents.findByName(IRON_LOOT.name()));
    }

    @Test
    void findByName_isEmptyForUnknownTalent() {
        // when / then
        assertEquals(Optional.empty(), talents.findByName(new TalentName("UNKNOWN")));
    }

    @Test
    void findAllByItemAndBonus_filtersOnItemAndBonus() {
        // when / then
        assertEquals(List.of(IRON_LOOT), talents.findAllByItemAndBonus(IRON, Bonus.LOOT_CHANCE));
        assertTrue(talents.findAllByItemAndBonus(STONE, Bonus.QUALITY).isEmpty());
    }

    @Test
    void findUnlockTalent_returnsUnlockTalentOfItem() {
        // when / then
        assertEquals(Optional.of(IRON_UNLOCK), talents.findUnlockTalent(IRON));
    }

    @Test
    void findUnlockTalent_isEmptyForItemWithoutUnlockTalent() {
        // when / then
        assertEquals(Optional.empty(), talents.findUnlockTalent(STONE));
    }

    @Test
    void findAll_returnsEveryTalent() {
        // when / then
        assertEquals(Set.of(IRON_UNLOCK, IRON_LOOT, STONE_LOOT), Set.copyOf(talents.findAll()));
    }
}
