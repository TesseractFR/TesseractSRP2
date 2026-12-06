package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentLockedException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerJobProgressionTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");
    private static final Material STONE = new Material("NODULE_SILICEUX");
    private static final JobProgressionCurve CURVE = new JobProgressionCurve(new JobLevel(5), Map.of(
            new JobLevel(2), new JobExperience(100),
            new JobLevel(3), new JobExperience(200),
            new JobLevel(4), new JobExperience(300),
            new JobLevel(5), new JobExperience(400)));

    private static final Talent IRON_UNLOCK = new Talent(new TalentName("IRON_UNLOCK"), Bonus.LOOT_CHANCE, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.025), Set.of());
    private static final Talent IRON_LOOT = new Talent(new TalentName("IRON_LOOT"), Bonus.LOOT_CHANCE, IRON, 2,
            List.of(new TalentPoints(2), new TalentPoints(3)), List.of(0.01, 0.02), Set.of(IRON_UNLOCK.name()));
    private static final Talent IRON_QUALITY = new Talent(new TalentName("IRON_QUALITY"), Bonus.QUALITY, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.01), Set.of(IRON_UNLOCK.name(), IRON_LOOT.name()));
    private static final Talent STONE_UNLOCK = new Talent(new TalentName("STONE_UNLOCK"), Bonus.LOOT_CHANCE, STONE, 1,
            List.of(TalentPoints.ONE), List.of(0.025), Set.of());
    private static final Talent STONE_QUALITY = new Talent(new TalentName("STONE_QUALITY"), Bonus.QUALITY, STONE, 1,
            List.of(TalentPoints.ONE), List.of(0.01), Set.of());
    private static final Talents TALENTS =
            Talents.of(List.of(IRON_UNLOCK, IRON_LOOT, IRON_QUALITY, STONE_UNLOCK, STONE_QUALITY));

    private static PlayerJobProgression progression(int level, long experience, int availablePoints,
                                                    Map<TalentName, Integer> talentLevels) {
        return new PlayerJobProgression(PLAYER, JOB_NAME, new JobLevel(level), new JobExperience(experience),
                new TalentPoints(availablePoints), talentLevels);
    }

    private static PlayerJobProgression progressionWithPoints(int availablePoints, Map<TalentName, Integer> talentLevels) {
        return progression(1, 0, availablePoints, talentLevels);
    }

    @Test
    void start_beginsAtLevelOneWithOnePointAndNoTalent() {
        // when
        PlayerJobProgression progression = PlayerJobProgression.start(PLAYER, JOB_NAME);

        // then
        assertEquals(PLAYER, progression.getPlayerId());
        assertEquals(JOB_NAME, progression.getJobName());
        assertEquals(JobLevel.FIRST, progression.getLevel());
        assertEquals(JobExperience.NONE, progression.getExperience());
        assertEquals(TalentPoints.ONE, progression.getAvailableTalentPoints());
        assertTrue(progression.getTalentLevels().isEmpty());
    }

    @Test
    void constructor_rejectsNegativeTalentLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class,
                () -> progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), -1)));
    }

    @Test
    void constructor_copiesTalentLevels() {
        // given
        Map<TalentName, Integer> talentLevels = new HashMap<>(Map.of(IRON_UNLOCK.name(), 1));
        PlayerJobProgression progression = progressionWithPoints(0, talentLevels);

        // when
        talentLevels.put(IRON_LOOT.name(), 2);

        // then
        assertEquals(Map.of(IRON_UNLOCK.name(), 1), progression.getTalentLevels());
    }

    @Test
    void getTalentLevels_isUnmodifiable() {
        // given
        PlayerJobProgression progression = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertThrows(UnsupportedOperationException.class,
                () -> progression.getTalentLevels().put(IRON_LOOT.name(), 1));
    }

    @Test
    void getTalentLevel_isZeroForTalentNeverPurchased() {
        // when / then
        assertEquals(0, PlayerJobProgression.start(PLAYER, JOB_NAME).getTalentLevel(IRON_LOOT.name()));
    }

    @Test
    void isTalentAvailable_isTrueForTalentWithoutParent() {
        // when / then
        assertTrue(PlayerJobProgression.start(PLAYER, JOB_NAME).isTalentAvailable(IRON_UNLOCK));
    }

    @Test
    void isTalentAvailable_dependsOnParents() {
        // given
        PlayerJobProgression withoutParent = progressionWithPoints(0, Map.of());
        PlayerJobProgression withParentAtZero = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 0));
        PlayerJobProgression withParent = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertFalse(withoutParent.isTalentAvailable(IRON_LOOT));
        assertFalse(withParentAtZero.isTalentAvailable(IRON_LOOT));
        assertTrue(withParent.isTalentAvailable(IRON_LOOT));
    }

    @Test
    void isTalentAvailable_needsOnlyOneParent() {
        // given
        PlayerJobProgression withFirstParent = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 1));
        PlayerJobProgression withSecondParent = progressionWithPoints(0, Map.of(IRON_LOOT.name(), 1));

        // when / then
        assertTrue(withFirstParent.isTalentAvailable(IRON_QUALITY));
        assertTrue(withSecondParent.isTalentAvailable(IRON_QUALITY));
    }

    @Test
    void findNextTalentPrice_returnsPriceOfNextLevel() {
        // given
        PlayerJobProgression progression = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 1, IRON_LOOT.name(), 1));

        // when / then
        assertEquals(Optional.of(new TalentPoints(3)), progression.findNextTalentPrice(IRON_LOOT));
    }

    @Test
    void findNextTalentPrice_isEmptyAtMaxLevel() {
        // given
        PlayerJobProgression progression = progressionWithPoints(0, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertEquals(Optional.empty(), progression.findNextTalentPrice(IRON_UNLOCK));
    }

    @Test
    void canPurchaseTalent_isTrueWhenAvailableAndAffordable() {
        // given
        PlayerJobProgression progression = progressionWithPoints(2, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertTrue(progression.canPurchaseTalent(IRON_LOOT));
    }

    @Test
    void canPurchaseTalent_isFalseWhenParentMissing() {
        // given
        PlayerJobProgression progression = progressionWithPoints(10, Map.of());

        // when / then
        assertFalse(progression.canPurchaseTalent(IRON_LOOT));
    }

    @Test
    void canPurchaseTalent_isFalseAtMaxLevel() {
        // given
        PlayerJobProgression progression = progressionWithPoints(10, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertFalse(progression.canPurchaseTalent(IRON_UNLOCK));
    }

    @Test
    void canPurchaseTalent_isFalseWithoutEnoughPoints() {
        // given
        PlayerJobProgression progression = progressionWithPoints(1, Map.of(IRON_UNLOCK.name(), 1));

        // when / then
        assertFalse(progression.canPurchaseTalent(IRON_LOOT));
    }

    @Test
    void purchaseTalent_debitsPriceAndRaisesTalentLevel() {
        // given
        PlayerJobProgression progression = progressionWithPoints(6, Map.of(IRON_UNLOCK.name(), 1, IRON_LOOT.name(), 1));

        // when
        progression.purchaseTalent(IRON_LOOT);

        // then
        assertEquals(2, progression.getTalentLevel(IRON_LOOT.name()));
        assertEquals(new TalentPoints(3), progression.getAvailableTalentPoints());
    }

    @Test
    void purchaseTalent_buysFirstLevelWithStartingPoint() {
        // given
        PlayerJobProgression progression = PlayerJobProgression.start(PLAYER, JOB_NAME);

        // when
        progression.purchaseTalent(IRON_UNLOCK);

        // then
        assertEquals(1, progression.getTalentLevel(IRON_UNLOCK.name()));
        assertEquals(new TalentPoints(0), progression.getAvailableTalentPoints());
    }

    @Test
    void purchaseTalent_throwsWhenParentMissing() {
        // given
        PlayerJobProgression progression = progressionWithPoints(10, Map.of());

        // when
        TalentLockedException exception =
                assertThrows(TalentLockedException.class, () -> progression.purchaseTalent(IRON_LOOT));

        // then
        assertEquals(PLAYER, exception.getPlayer());
        assertEquals(JOB_NAME, exception.getJobName());
        assertEquals(IRON_LOOT.name(), exception.getTalentName());
        assertEquals(new TalentPoints(10), progression.getAvailableTalentPoints());
        assertEquals(0, progression.getTalentLevel(IRON_LOOT.name()));
    }

    @Test
    void purchaseTalent_throwsAtMaxLevel() {
        // given
        PlayerJobProgression progression = progressionWithPoints(10, Map.of(IRON_UNLOCK.name(), 1, IRON_LOOT.name(), 2));

        // when
        TalentMaxLevelReachedException exception =
                assertThrows(TalentMaxLevelReachedException.class, () -> progression.purchaseTalent(IRON_LOOT));

        // then
        assertEquals(PLAYER, exception.getPlayer());
        assertEquals(JOB_NAME, exception.getJobName());
        assertEquals(IRON_LOOT.name(), exception.getTalentName());
        assertEquals(2, exception.getMaxLevel());
        assertEquals(new TalentPoints(10), progression.getAvailableTalentPoints());
        assertEquals(2, progression.getTalentLevel(IRON_LOOT.name()));
    }

    @Test
    void purchaseTalent_throwsWithoutEnoughPoints() {
        // given
        PlayerJobProgression progression = progressionWithPoints(1, Map.of(IRON_UNLOCK.name(), 1));

        // when
        NotEnoughTalentPointsException exception =
                assertThrows(NotEnoughTalentPointsException.class, () -> progression.purchaseTalent(IRON_LOOT));

        // then
        assertEquals(PLAYER, exception.getPlayer());
        assertEquals(JOB_NAME, exception.getJobName());
        assertEquals(IRON_LOOT.name(), exception.getTalentName());
        assertEquals(new TalentPoints(2), exception.getPrice());
        assertEquals(TalentPoints.ONE, exception.getAvailablePoints());
        assertEquals(TalentPoints.ONE, progression.getAvailableTalentPoints());
        assertEquals(0, progression.getTalentLevel(IRON_LOOT.name()));
    }

    @Test
    void addExperience_keepsLevelBelowThreshold() {
        // given
        PlayerJobProgression progression = progression(1, 40, 0, Map.of());

        // when
        int levelsGained = progression.addExperience(new JobExperience(59), CURVE);

        // then
        assertEquals(0, levelsGained);
        assertEquals(JobLevel.FIRST, progression.getLevel());
        assertEquals(new JobExperience(99), progression.getExperience());
        assertEquals(new TalentPoints(0), progression.getAvailableTalentPoints());
    }

    @Test
    void addExperience_gainsOneLevelAndOnePointAndKeepsRemainder() {
        // given
        PlayerJobProgression progression = progression(1, 40, 0, Map.of());

        // when
        int levelsGained = progression.addExperience(new JobExperience(70), CURVE);

        // then
        assertEquals(1, levelsGained);
        assertEquals(new JobLevel(2), progression.getLevel());
        assertEquals(new JobExperience(10), progression.getExperience());
        assertEquals(TalentPoints.ONE, progression.getAvailableTalentPoints());
    }

    @Test
    void addExperience_gainsSeveralLevelsAtOnce() {
        // given : du niveau 1, il faut 100 puis 200 puis 300 d'expérience pour atteindre le niveau 4
        PlayerJobProgression progression = progression(1, 0, 1, Map.of());

        // when
        int levelsGained = progression.addExperience(new JobExperience(650), CURVE);

        // then
        assertEquals(3, levelsGained);
        assertEquals(new JobLevel(4), progression.getLevel());
        assertEquals(new JobExperience(50), progression.getExperience());
        assertEquals(new TalentPoints(4), progression.getAvailableTalentPoints());
    }

    @Test
    void addExperience_stopsAtMaxLevelAndDropsRemainder() {
        // given : il faut 400 d'expérience pour passer du niveau 4 au niveau 5, le maximum
        PlayerJobProgression progression = progression(4, 0, 0, Map.of());

        // when
        int levelsGained = progression.addExperience(new JobExperience(10_000), CURVE);

        // then
        assertEquals(1, levelsGained);
        assertEquals(new JobLevel(5), progression.getLevel());
        assertEquals(JobExperience.NONE, progression.getExperience());
        assertEquals(TalentPoints.ONE, progression.getAvailableTalentPoints());
    }

    @Test
    void addExperience_isIgnoredAtMaxLevel() {
        // given
        PlayerJobProgression progression = progression(5, 0, 0, Map.of());

        // when
        int levelsGained = progression.addExperience(new JobExperience(500), CURVE);

        // then
        assertEquals(0, levelsGained);
        assertEquals(new JobLevel(5), progression.getLevel());
        assertEquals(JobExperience.NONE, progression.getExperience());
        assertEquals(new TalentPoints(0), progression.getAvailableTalentPoints());
    }

    @Test
    void isItemUnlocked_isFalseUntilFirstLootChanceTalentPurchased() {
        // given
        PlayerJobProgression progression = PlayerJobProgression.start(PLAYER, JOB_NAME);

        // when
        boolean lockedBefore = progression.isItemUnlocked(IRON, TALENTS);
        progression.purchaseTalent(IRON_UNLOCK);
        boolean unlockedAfter = progression.isItemUnlocked(IRON, TALENTS);

        // then
        assertFalse(lockedBefore);
        assertTrue(unlockedAfter);
    }

    @Test
    void isItemUnlocked_isTrueWithAnyLootChanceTalentOfItem() {
        // given : niveau acquis avant que la configuration ne change les parents
        PlayerJobProgression progression = progressionWithPoints(0, Map.of(IRON_LOOT.name(), 1));

        // when / then
        assertTrue(progression.isItemUnlocked(IRON, TALENTS));
        assertFalse(progression.isItemUnlocked(STONE, TALENTS));
    }

    @Test
    void isItemUnlocked_ignoresOtherBonuses() {
        // given
        PlayerJobProgression progression = progressionWithPoints(0, Map.of(STONE_QUALITY.name(), 1));

        // when / then
        assertFalse(progression.isItemUnlocked(STONE, TALENTS));
    }
}
