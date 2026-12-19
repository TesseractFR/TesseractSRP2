package onl.tesseract.srp.job.domain.model.progression;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerJobProgressionTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final JobName MINER = new JobName("mineur");
    private static final TalentName UNLOCK = new TalentName("MINEUR_TITANE_UNLOCK");
    private static final TalentName QUALITY = new TalentName("MINEUR_TITANE_QUALITY_1");
    private static final TalentName MONEY = new TalentName("MINEUR_TITANE_MONEY_1");
    /** Niveau 2 à 100 XP, niveau 3 à 200 XP de plus, niveau 4 (maximal) à 300 XP de plus. */
    private static final ExperienceCurve CURVE = new ExperienceCurve(
            List.of(new XPAmount(100), new XPAmount(200), new XPAmount(300)));

    private static TalentLevel level(int value) {
        return new TalentLevel(value);
    }

    /** Prix de chaque niveau du talent, du niveau 1 au dernier. */
    private static Map<TalentLevel, TalentPoints> prices(int... pricePerLevel) {
        Map<TalentLevel, TalentPoints> prices = new HashMap<>();
        for (int index = 0; index < pricePerLevel.length; index++) {
            prices.put(level(index + 1), new TalentPoints(pricePerLevel[index]));
        }
        return prices;
    }

    private static Talent talent(TalentName name, Set<TalentName> parents, Map<TalentLevel, TalentPoints> prices) {
        Map<TalentLevel, TalentBonusValue> values = new HashMap<>();
        prices.keySet().forEach(talentLevel -> values.put(talentLevel, new TalentBonusValue(0.01 * talentLevel.value())));
        return Talent.builder()
                .name(name)
                .maxLevel(level(prices.size()))
                .bonus(Bonus.LOOT_CHANCE)
                .parents(parents)
                .pricePerLevel(prices)
                .item(new Material("TITANE", new XPAmount(5)))
                .values(values)
                .build();
    }

    private static final Talent UNLOCK_TALENT = talent(UNLOCK, Set.of(), prices(1));

    private static PlayerJobProgression progression(int level, int availablePoints, Map<TalentName, TalentLevel> talents) {
        return new PlayerJobProgression(PLAYER, MINER, new JobLevel(level), XPAmount.ZERO,
                new TalentPoints(availablePoints), talents);
    }

    @Test
    void constructor_startsAtLevelOneWithOneTalentPoint() {
        // when
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // then
        assertEquals(JobLevel.START, progression.getLevel());
        assertEquals(XPAmount.ZERO, progression.getExperience());
        assertEquals(new TalentPoints(1), progression.getAvailableTalentPoints());
        assertTrue(progression.getTalentLevels().isEmpty());
    }

    @Test
    void constructor_rejectsNegativeTalentLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> progression(1, 0, Map.of(UNLOCK, new TalentLevel(-1))));
    }

    @Test
    void gainExperience_keepsExperienceBelowNextLevelCost() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when
        int levelsGained = progression.gainExperience(new XPAmount(99), CURVE);

        // then
        assertEquals(0, levelsGained);
        assertEquals(JobLevel.START, progression.getLevel());
        assertEquals(new XPAmount(99), progression.getExperience());
    }

    @Test
    void gainExperience_levelsUpAndKeepsSurplus() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when
        int levelsGained = progression.gainExperience(new XPAmount(130), CURVE);

        // then
        assertEquals(1, levelsGained);
        assertEquals(new JobLevel(2), progression.getLevel());
        assertEquals(new XPAmount(30), progression.getExperience());
        assertEquals(new TalentPoints(2), progression.getAvailableTalentPoints());
    }

    @Test
    void gainExperience_passesSeveralLevelsAtOnce() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when
        int levelsGained = progression.gainExperience(new XPAmount(350), CURVE);

        // then
        assertEquals(2, levelsGained);
        assertEquals(new JobLevel(3), progression.getLevel());
        assertEquals(new XPAmount(50), progression.getExperience());
        assertEquals(new TalentPoints(3), progression.getAvailableTalentPoints());
    }

    @Test
    void gainExperience_dropsExperienceAtMaxLevel() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when
        int levelsGained = progression.gainExperience(new XPAmount(1000), CURVE);
        int levelsGainedAfterMax = progression.gainExperience(new XPAmount(500), CURVE);

        // then
        assertEquals(3, levelsGained);
        assertEquals(0, levelsGainedAfterMax);
        assertEquals(CURVE.getMaxLevel(), progression.getLevel());
        assertEquals(XPAmount.ZERO, progression.getExperience());
        assertEquals(new TalentPoints(4), progression.getAvailableTalentPoints());
    }

    @Test
    void buyTalentLevel_spendsPriceAndRaisesLevel() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when
        progression.buyTalentLevel(UNLOCK_TALENT);

        // then
        assertEquals(level(1), progression.getTalentLevel(UNLOCK));
        assertEquals(new TalentPoints(0), progression.getAvailableTalentPoints());
    }

    @Test
    void buyTalentLevel_buysOneLevelAtATimeAtThatLevelPrice() {
        // given
        Talent quality = talent(QUALITY, Set.of(UNLOCK), prices(1, 2, 3));
        PlayerJobProgression progression = progression(5, 3, Map.of(UNLOCK, level(1), QUALITY, level(1)));

        // when
        progression.buyTalentLevel(quality);

        // then
        assertEquals(level(2), progression.getTalentLevel(QUALITY));
        assertEquals(new TalentPoints(1), progression.getAvailableTalentPoints());
    }

    @Test
    void buyTalentLevel_throwsWhenMaxLevelReached() {
        // given
        PlayerJobProgression progression = progression(3, 3, Map.of(UNLOCK, level(1)));

        // when / then
        assertThrows(TalentMaxLevelReachedException.class, () -> progression.buyTalentLevel(UNLOCK_TALENT));
        assertEquals(new TalentPoints(3), progression.getAvailableTalentPoints());
    }

    @Test
    void buyTalentLevel_throwsWhenNoParentHasALevel() {
        // given
        Talent quality = talent(QUALITY, Set.of(UNLOCK), prices(1, 2, 3));
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER);

        // when / then
        assertThrows(TalentNotAccessibleException.class, () -> progression.buyTalentLevel(quality));
        assertEquals(level(0), progression.getTalentLevel(QUALITY));
    }

    @Test
    void buyTalentLevel_throwsWhenNotEnoughPoints() {
        // given
        Talent quality = talent(QUALITY, Set.of(UNLOCK), prices(2, 2, 3));
        PlayerJobProgression progression = progression(2, 1, Map.of(UNLOCK, level(1)));

        // when / then
        NotEnoughTalentPointsException exception = assertThrows(NotEnoughTalentPointsException.class,
                () -> progression.buyTalentLevel(quality));
        assertEquals(new TalentPoints(2), exception.getPrice());
        assertEquals(new TalentPoints(1), progression.getAvailableTalentPoints());
    }

    @Test
    void isTalentAccessible_returnsTrueWithoutParent() {
        // when / then
        assertTrue(new PlayerJobProgression(PLAYER, MINER).isTalentAccessible(UNLOCK_TALENT));
    }

    @Test
    void isTalentAccessible_returnsTrueWhenOneParentOfSeveralHasALevel() {
        // given
        Talent money = talent(MONEY, Set.of(UNLOCK, QUALITY), prices(1, 2, 3));
        PlayerJobProgression progression = progression(1, 0, Map.of(UNLOCK, level(1)));

        // when / then
        assertTrue(progression.isTalentAccessible(money));
    }

    @Test
    void isTalentAccessible_returnsFalseWhenNoParentHasALevel() {
        // given
        Talent money = talent(MONEY, Set.of(UNLOCK, QUALITY), prices(1, 2, 3));

        // when / then
        assertFalse(new PlayerJobProgression(PLAYER, MINER).isTalentAccessible(money));
    }

    @Test
    void canBuyTalentLevel_returnsFalseWhenNotEnoughPoints() {
        // given
        PlayerJobProgression progression = progression(1, 0, Map.of());

        // when / then
        assertFalse(progression.canBuyTalentLevel(UNLOCK_TALENT));
    }

    @Test
    void canBuyTalentLevel_returnsFalseAtMaxLevel() {
        // given
        PlayerJobProgression progression = progression(3, 3, Map.of(UNLOCK, level(1)));

        // when / then
        assertFalse(progression.canBuyTalentLevel(UNLOCK_TALENT));
    }

    @Test
    void canBuyTalentLevel_returnsTrueWhenAccessibleAndAffordable() {
        // when / then
        assertTrue(new PlayerJobProgression(PLAYER, MINER).canBuyTalentLevel(UNLOCK_TALENT));
    }

    @Test
    void resetTalents_clearsTalentsAndRefundsAllPointsKeepingLevelAndExperience() {
        // given
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, MINER, new JobLevel(3), new XPAmount(40),
                new TalentPoints(0), Map.of(UNLOCK, level(1), QUALITY, level(2)));

        // when
        progression.resetTalents();

        // then
        assertTrue(progression.getTalentLevels().isEmpty());
        assertEquals(new TalentPoints(3), progression.getAvailableTalentPoints());
        assertEquals(new JobLevel(3), progression.getLevel());
        assertEquals(new XPAmount(40), progression.getExperience());
    }

    @Test
    void getTotalTalentPoints_isOnePlusOnePerLevelPassed() {
        // when / then
        assertEquals(new TalentPoints(1), progression(1, 0, Map.of()).getTotalTalentPoints());
        assertEquals(new TalentPoints(5), progression(5, 0, Map.of()).getTotalTalentPoints());
    }
}
