package onl.tesseract.srp.commission.domain.model.board;

import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.exception.InvalidUsageTaxRateException;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommissionBoardModelTest {

    private static final CommissionBoardId BOARD_ID = new CommissionBoardId(1);
    private static final GuildId GUILD_ID = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final UsageTaxRate USAGE_TAX_RATE = new UsageTaxRate(25);

    private static CommissionBoard guildBoard() {
        return CommissionBoard.guildBoard(BOARD_ID, GUILD_ID, CommissionBoardLevels.GUILD_BOARD_START, USAGE_TAX_RATE);
    }

    @Test
    void upgrade_raisesOnlyTheChosenLevel() {
        // when
        CommissionBoardLevels upgradedLevels = CommissionBoardLevels.GUILD_BOARD_START.withUpgrade(CommissionBoardUpgradeType.CRAFT_SLOTS);

        // then
        assertEquals(2, upgradedLevels.craftSlots());
        assertEquals(CommissionBoardLevels.GUILD_BOARD_START.harvestSlots(), upgradedLevels.harvestSlots());
        assertEquals(CommissionBoardLevels.GUILD_BOARD_START.boardTier(), upgradedLevels.boardTier());
    }

    @Test
    void usageTaxRate_throwsAboveTheMaximum() {
        // when / then
        assertThrows(InvalidUsageTaxRateException.class, () -> new UsageTaxRate(UsageTaxRate.MAX_PERCENT + 1));
    }

    @Test
    void changeUsageTax_throwsAndKeepsTheRateOnTheSpawnBoard() {
        // given
        CommissionBoard spawnBoard = CommissionBoard.spawnBoard(BOARD_ID, 6);
        UsageTaxRate newUsageTaxRate = new UsageTaxRate(10);

        // when / then
        assertThrows(IllegalStateException.class, () -> spawnBoard.changeUsageTax(newUsageTaxRate));
        assertEquals(UsageTaxRate.ZERO, spawnBoard.getUsageTaxRate());
    }

    @Test
    void upgrade_throwsAndKeepsTheLevelsOnTheSpawnBoard() {
        // given
        CommissionBoard spawnBoard = CommissionBoard.spawnBoard(BOARD_ID, 6);

        // when / then
        assertThrows(IllegalStateException.class, () -> spawnBoard.upgrade(CommissionBoardUpgradeType.HARVEST_SLOTS));
        assertEquals(CommissionBoardLevels.forSpawnBoard(6), spawnBoard.getLevels());
    }

    @Test
    void computeUsageTaxOn_roundsDownSoThatThePlayerIsNeverOvertaxed() {
        // given : 25 % de 10 lys donne 2,5 lys
        CommissionBoard commissionBoard = guildBoard();

        // when
        int usageTax = commissionBoard.computeUsageTaxOn(10);

        // then
        assertEquals(2, usageTax);
    }

    @Test
    void findAllParts_givesOnlyThePublicPartOnTheSpawnBoard() {
        // given
        CommissionBoard spawnBoard = CommissionBoard.spawnBoard(BOARD_ID, 6);

        // when / then
        assertEquals(Set.of(CommissionBoardPart.PUBLIC), Set.copyOf(spawnBoard.findAllParts()));
        assertEquals(Set.of(CommissionBoardPart.PUBLIC, CommissionBoardPart.GUILD), Set.copyOf(guildBoard().findAllParts()));
    }

    @Test
    void changeSpawnSlots_throwsAndKeepsTheLevelsOnAGuildBoard() {
        // given
        CommissionBoard commissionBoard = guildBoard();

        // when / then
        assertThrows(IllegalStateException.class, () -> commissionBoard.changeSpawnSlots(4));
        assertEquals(CommissionBoardLevels.GUILD_BOARD_START, commissionBoard.getLevels());
    }

    @Test
    void levelsConstructor_throwsOnAnInvalidLevel() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(0, 1, 1, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 0, 1, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 0, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 1, -1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 1, 1, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 1, 1, 1, -1));
    }

    @Test
    void deliveryProgressConstructor_throwsWhenTheDeliveredCountIsNegative() {
        // given
        CommissionBoardDeliveryRequirement requirement = new CommissionBoardDeliveryRequirement(CommissionType.HARVEST, Quality.GOOD, 10);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardDeliveryProgress(requirement, -1));
    }

    @Test
    void upgradeStepConstructor_throwsWhenTheRequiredBoardTierIsNotPositive() {
        // given
        MoneyValue cost = MoneyValue.of(100);
        List<CommissionBoardDeliveryRequirement> noDelivery = List.of();

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardUpgradeStep(cost, 0, noDelivery));
    }

    @Test
    void computeUsageTaxOn_throwsOnANegativeAmount() {
        // given
        CommissionBoard commissionBoard = guildBoard();

        // when / then
        assertThrows(IllegalArgumentException.class, () -> commissionBoard.computeUsageTaxOn(-1));
    }

    @Test
    void boardIdConstructor_throwsWhenTheValueIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardId(0));
    }

    @Test
    // Le null est voulu : le test vérifie que la création du tableau le refuse.
    @SuppressWarnings("DataFlowIssue")
    void guildBoard_throwsWithoutAGuild() {
        // when / then
        assertThrows(NullPointerException.class,
                () -> CommissionBoard.guildBoard(BOARD_ID, null, CommissionBoardLevels.GUILD_BOARD_START, USAGE_TAX_RATE));
    }

    @ParameterizedTest
    @EnumSource(CommissionBoardUpgradeType.class)
    void withUpgrade_raisesOnlyTheChosenLevel(CommissionBoardUpgradeType upgradeType) {
        // given
        CommissionBoardLevels levels = CommissionBoardLevels.GUILD_BOARD_START;

        // when
        CommissionBoardLevels upgradedLevels = levels.withUpgrade(upgradeType);

        // then
        for (CommissionBoardUpgradeType otherType : CommissionBoardUpgradeType.values()) {
            int expectedLevel = levels.getLevel(otherType) + (otherType == upgradeType ? 1 : 0);
            assertEquals(expectedLevel, upgradedLevels.getLevel(otherType), otherType.name());
        }
    }

    @Test
    void levelsConstructor_throwsAboveTheMaximumSlots() {
        // given
        int tooManySlots = CommissionBoardLevels.MAX_SLOTS + 1;

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 1, tooManySlots, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardLevels(1, 1, 1, 1, tooManySlots, 0));
    }

    @Test
    void usageTaxRate_throwsWhenNegative() {
        // when / then
        assertThrows(InvalidUsageTaxRateException.class, () -> new UsageTaxRate(-1));
    }

    @Test
    void deliveryRequirementConstructor_throwsWhenTheItemCountIsNotPositive() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new CommissionBoardDeliveryRequirement(CommissionType.HARVEST, Quality.GOOD, 0));
    }

    @Test
    void areAllMet_isTrueOnlyWhenEveryConditionIsMet() {
        // given
        CommissionBoardDeliveryRequirement requirement = new CommissionBoardDeliveryRequirement(CommissionType.HARVEST, Quality.GOOD, 10);
        CommissionBoardUpgradeStep step = new CommissionBoardUpgradeStep(MoneyValue.of(100), 1, List.of(requirement));
        List<CommissionBoardDeliveryProgress> deliveriesMet = List.of(new CommissionBoardDeliveryProgress(requirement, 10));
        List<CommissionBoardDeliveryProgress> deliveriesMissing = List.of(new CommissionBoardDeliveryProgress(requirement, 9));

        // when / then
        assertTrue(new CommissionBoardUpgradeConditions(step, true, true, deliveriesMet).areAllMet());
        assertFalse(new CommissionBoardUpgradeConditions(step, false, true, deliveriesMet).areAllMet());
        assertFalse(new CommissionBoardUpgradeConditions(step, true, false, deliveriesMet).areAllMet());
        assertFalse(new CommissionBoardUpgradeConditions(step, true, true, deliveriesMissing).areAllMet());
    }

    @Test
    void hasDeliveries_isTrueWhenTheStepHasNoDeliveryCondition() {
        // given
        CommissionBoardUpgradeStep step = new CommissionBoardUpgradeStep(MoneyValue.of(100), 1, List.of());

        // when / then
        assertTrue(new CommissionBoardUpgradeConditions(step, true, true, List.of()).hasDeliveries());
    }
}
