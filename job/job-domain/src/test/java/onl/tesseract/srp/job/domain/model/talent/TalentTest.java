package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TalentTest {

    private static final TalentName NAME = new TalentName("MINEUR_POUSSIERE_DE_FER_LOOT_CHANCE_1");
    private static final Material ITEM = new Material("POUSSIERE_DE_FER");

    private static List<TalentPoints> prices(int... values) {
        List<TalentPoints> prices = new ArrayList<>();
        for (int value : values) {
            prices.add(new TalentPoints(value));
        }
        return prices;
    }

    private static Talent lootChanceTalent() {
        return new Talent(NAME, Bonus.LOOT_CHANCE, ITEM, 3, prices(1, 2, 3), List.of(0.01, 0.02, 0.03), Set.of());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void constructor_rejectsMaxLevelBelowOne(int maxLevel) {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.LOOT_CHANCE, ITEM, maxLevel, List.of(), List.of(), Set.of()));
    }

    @Test
    void constructor_rejectsPriceCountDifferentFromMaxLevel() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.LOOT_CHANCE, ITEM, 3, prices(1, 2), List.of(0.01, 0.02, 0.03), Set.of()));
    }

    @Test
    void constructor_rejectsValueCountDifferentFromMaxLevel() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.QUALITY, ITEM, 3, prices(1, 2, 3), List.of(0.01, 0.02), Set.of()));
    }

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.MONEY, ITEM, 2, prices(1, 2), List.of(0.01, -0.02), Set.of()));
    }

    @Test
    void constructor_rejectsUnlockTalentWithSeveralLevels() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.UNLOCK, ITEM, 2, prices(1, 2), List.of(), Set.of()));
    }

    @Test
    void constructor_rejectsUnlockTalentWithValues() {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new Talent(NAME, Bonus.UNLOCK, ITEM, 1, prices(1), List.of(0.5), Set.of()));
    }

    @Test
    void constructor_acceptsUnlockTalentWithoutValue() {
        // when
        Talent talent = new Talent(NAME, Bonus.UNLOCK, ITEM, 1, prices(1), List.of(), Set.of());

        // then
        assertEquals(List.of(), talent.values());
    }

    @Test
    void constructor_copiesCollections() {
        // given
        List<TalentPoints> prices = prices(1);
        List<Double> values = new ArrayList<>(List.of(0.1));
        Set<TalentName> parents = new HashSet<>(Set.of(new TalentName("PARENT")));
        Talent talent = new Talent(NAME, Bonus.XP, ITEM, 1, prices, values, parents);

        // when
        prices.add(new TalentPoints(9));
        values.add(0.9);
        parents.add(new TalentName("OTHER"));

        // then
        assertEquals(prices(1), talent.prices());
        assertEquals(List.of(0.1), talent.values());
        assertEquals(Set.of(new TalentName("PARENT")), talent.parents());
    }

    @Test
    void getValue_returnsZeroAtLevelZero() {
        // when / then
        assertEquals(0.0, lootChanceTalent().getValue(0));
    }

    @Test
    void getValue_returnsValueOfLevel() {
        // when / then
        assertEquals(0.01, lootChanceTalent().getValue(1));
        assertEquals(0.03, lootChanceTalent().getValue(3));
    }

    @Test
    void getValue_countsLevelAboveMaxAsMaxLevel() {
        // when / then
        assertEquals(0.03, lootChanceTalent().getValue(5));
    }

    @Test
    void getValue_returnsZeroForUnlockTalent() {
        // given
        Talent talent = new Talent(NAME, Bonus.UNLOCK, ITEM, 1, prices(1), List.of(), Set.of());

        // when / then
        assertEquals(0.0, talent.getValue(1));
    }

    @Test
    void findPriceForLevel_returnsPriceOfLevel() {
        // when / then
        assertEquals(Optional.of(new TalentPoints(1)), lootChanceTalent().findPriceForLevel(1));
        assertEquals(Optional.of(new TalentPoints(3)), lootChanceTalent().findPriceForLevel(3));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4})
    void findPriceForLevel_isEmptyOutsideLevels(int level) {
        // when / then
        assertEquals(Optional.empty(), lootChanceTalent().findPriceForLevel(level));
    }
}
