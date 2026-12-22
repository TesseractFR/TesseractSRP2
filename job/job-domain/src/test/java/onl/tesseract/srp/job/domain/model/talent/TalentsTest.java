package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TalentsTest {

    private static final Talent TITANIUM_UNLOCK = talent("TITANE_UNLOCK", "TITANE", Bonus.LOOT_CHANCE, Set.of());
    private static final Talent TITANIUM_LOOT = talent("TITANE_LOOT", "TITANE", Bonus.LOOT_CHANCE,
            Set.of(TITANIUM_UNLOCK.name()));
    private static final Talent TITANIUM_QUALITY = talent("TITANE_QUALITY", "TITANE", Bonus.QUALITY, Set.of());
    private static final Talent SILVER_UNLOCK = talent("ARGENT_UNLOCK", "ARGENT", Bonus.LOOT_CHANCE,
            Set.of(TITANIUM_LOOT.name()));

    private static final Talents TALENTS = new Talents(Map.of(
            TITANIUM_UNLOCK.name(), TITANIUM_UNLOCK,
            TITANIUM_LOOT.name(), TITANIUM_LOOT,
            TITANIUM_QUALITY.name(), TITANIUM_QUALITY,
            SILVER_UNLOCK.name(), SILVER_UNLOCK));

    private static Talent talent(String name, String item, Bonus bonus, Set<TalentName> parents) {
        return Talent.builder()
                .name(new TalentName(name))
                .maxLevel(new TalentLevel(1))
                .bonus(bonus)
                .parents(parents)
                .pricePerLevel(Map.of(new TalentLevel(1), new TalentPoints(1)))
                .item(new Material(item, new XPAmount(5)))
                .values(Map.of(new TalentLevel(1), new TalentBonusValue(0.025)))
                .build();
    }

    @Test
    void isUnlockTalent_returnsTrueForFirstLootChanceTalentOfItem() {
        // when / then
        assertTrue(TALENTS.isUnlockTalent(TITANIUM_UNLOCK));
        assertTrue(TALENTS.isUnlockTalent(SILVER_UNLOCK));
    }

    @Test
    void isUnlockTalent_returnsFalseWhenParentTargetsSameItem() {
        // when / then
        assertFalse(TALENTS.isUnlockTalent(TITANIUM_LOOT));
    }

    @Test
    void isUnlockTalent_returnsFalseForOtherBonus() {
        // when / then
        assertFalse(TALENTS.isUnlockTalent(TITANIUM_QUALITY));
    }

    @Test
    void findUnlockTalents_returnsOneTalentPerItem() {
        // when / then
        assertEquals(Set.of(TITANIUM_UNLOCK, SILVER_UNLOCK), Set.copyOf(TALENTS.findUnlockTalents()));
    }

    @Test
    void findImprovementsByItem_returnsTalentsOfItemExceptItsUnlock() {
        // when
        List<Talent> improvements = TALENTS.findImprovementsByItem(TITANIUM_UNLOCK.item());

        // then
        assertEquals(Set.of(TITANIUM_LOOT, TITANIUM_QUALITY), Set.copyOf(improvements));
    }
}
