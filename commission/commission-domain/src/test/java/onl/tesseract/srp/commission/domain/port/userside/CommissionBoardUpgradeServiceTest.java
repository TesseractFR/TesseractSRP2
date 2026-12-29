package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryProgress;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeConditions;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryRequirement;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeStep;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardManagementNotAllowedException;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardTierTooLowException;
import onl.tesseract.srp.commission.domain.model.exception.NotEnoughBankMoneyException;
import onl.tesseract.srp.commission.domain.model.exception.NotEnoughDeliveredItemsException;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardUpgradeMaxLevelReachedException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardRepository;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardUpgradeRepository;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionRepository;
import onl.tesseract.srp.commission.domain.port.serverside.GuildBankPort;
import onl.tesseract.srp.commission.domain.port.serverside.GuildMembershipPort;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommissionBoardUpgradeServiceTest {

    private static final CommissionBoardId GUILD_BOARD_ID = new CommissionBoardId(1);
    private static final CommissionBoardId SPAWN_BOARD_ID = new CommissionBoardId(2);
    private static final GuildId GUILD_ID = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId MANAGER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final PlayerId EXTERNAL = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000020"));
    private static final UsageTaxRate USAGE_TAX_RATE = new UsageTaxRate(25);
    private static final CommissionBoardDeliveryRequirement GOOD_HARVEST = new CommissionBoardDeliveryRequirement(CommissionType.HARVEST, Quality.GOOD, new ItemQuantity(100));

    private CommissionBoardRepository commissionBoardRepository;
    private CommissionBoardUpgradeRepository commissionBoardUpgradeRepository;
    private CommissionRepository commissionRepository;
    private GuildBankPort guildBankPort;
    private CommissionBoardService commissionBoardService;
    private GuildMembershipPort guildMembershipPort;
    private CommissionBoardRefillService commissionBoardRefillService;
    private CommissionBoardUpgradeService commissionBoardUpgradeService;
    private GuildCommissionBoard guildBoard;

    @BeforeEach
    void setUp() {
        commissionBoardRepository = mock(CommissionBoardRepository.class);
        commissionBoardUpgradeRepository = mock(CommissionBoardUpgradeRepository.class);
        commissionRepository = mock(CommissionRepository.class);
        guildBankPort = mock(GuildBankPort.class);
        commissionBoardService = mock(CommissionBoardService.class);
        guildMembershipPort = mock(GuildMembershipPort.class);
        commissionBoardRefillService = mock(CommissionBoardRefillService.class);
        CommissionBoardAccessService commissionBoardAccessService = new CommissionBoardAccessService(guildMembershipPort);
        commissionBoardUpgradeService = new CommissionBoardUpgradeService(commissionBoardRepository, commissionBoardUpgradeRepository,
                commissionRepository, guildBankPort, commissionBoardService, commissionBoardAccessService, commissionBoardRefillService);
        guildBoard = new GuildCommissionBoard(GUILD_BOARD_ID, GUILD_ID, CommissionBoardLevels.GUILD_BOARD_START, USAGE_TAX_RATE);

        when(commissionBoardService.getById(GUILD_BOARD_ID)).thenReturn(guildBoard);
        when(guildMembershipPort.canManageBoard(GUILD_ID, MANAGER)).thenReturn(true);
        when(commissionBoardUpgradeRepository.findUpgradeStep(CommissionBoardUpgradeType.HARVEST_SLOTS, 2))
                .thenReturn(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(1000), 1, List.of())));
        when(commissionBoardUpgradeRepository.findUpgradeStep(CommissionBoardUpgradeType.BOARD_TIER, 2))
                .thenReturn(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(1000), 1, List.of(GOOD_HARVEST))));
        when(guildBankPort.getBankBalance(GUILD_ID)).thenReturn(MoneyValue.of(1000));
    }

    @Test
    void upgradeBoard_paysWithTheBankThenSavesAndFillsTheNewSlot() {
        // when
        commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS);

        // then
        assertEquals(2, guildBoard.getLevels().harvestSlots());
        assertEquals(1, guildBoard.getLevels().craftSlots());
        verify(guildBankPort).withdraw(GUILD_ID, MoneyValue.of(1000));
        verify(commissionBoardRepository).save(guildBoard);
        verify(commissionBoardRefillService).refillBoard(guildBoard);
    }

    @Test
    void upgradeBoard_throwsWhenThePlayerCannotManageTheBoard() {
        // when / then
        assertThrows(CommissionBoardManagementNotAllowedException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(EXTERNAL, GUILD_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS));
        verify(guildBankPort, never()).withdraw(any(), any());
    }

    @Test
    void upgradeBoard_throwsOnTheSpawnBoard() {
        // given
        when(commissionBoardService.getById(SPAWN_BOARD_ID)).thenReturn(new SpawnCommissionBoard(SPAWN_BOARD_ID, 6));

        // when / then
        assertThrows(CommissionBoardManagementNotAllowedException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(MANAGER, SPAWN_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS));
    }

    @Test
    void upgradeBoard_throwsAtTheMaximumLevel() {
        // given
        when(commissionBoardUpgradeRepository.findUpgradeStep(CommissionBoardUpgradeType.HARVEST_SLOTS, 2)).thenReturn(Optional.empty());

        // when / then
        assertThrows(CommissionBoardUpgradeMaxLevelReachedException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS));
    }

    @Test
    void upgradeBoard_throwsAndKeepsTheBankWhenTheBoardTierIsTooLow() {
        // given
        when(commissionBoardUpgradeRepository.findUpgradeStep(CommissionBoardUpgradeType.HARVEST_SLOTS, 2))
                .thenReturn(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(1000), 2, List.of())));

        // when / then
        assertThrows(CommissionBoardTierTooLowException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS));
        verify(guildBankPort, never()).withdraw(any(), any());
    }

    @Test
    void upgradeBoard_throwsAndKeepsTheBankWhenTheBoardHasNotReceivedEnoughDeliveries() {
        // given
        when(commissionRepository.countDeliveredItemsAtLeast(GUILD_BOARD_ID, CommissionType.HARVEST, Quality.GOOD)).thenReturn(new ItemQuantity(99));

        // when / then
        assertThrows(NotEnoughDeliveredItemsException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.BOARD_TIER));
        verify(guildBankPort, never()).withdraw(any(), any());
    }

    @Test
    void upgradeBoard_raisesTheBoardTierOnceTheDeliveriesAreMet() {
        // given : 100 items livrés en qualité bonne ou mieux, pour 100 demandés
        when(commissionRepository.countDeliveredItemsAtLeast(GUILD_BOARD_ID, CommissionType.HARVEST, Quality.GOOD)).thenReturn(new ItemQuantity(100));

        // when
        commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.BOARD_TIER);

        // then
        assertEquals(2, guildBoard.getLevels().boardTier());
    }

    @Test
    void findNextUpgradeConditions_reportsEachConditionOfTheNextStep() {
        // given : 1 500 lys en banque pour un palier à 1 000, 40 items livrés sur 100
        when(guildBankPort.getBankBalance(GUILD_ID)).thenReturn(MoneyValue.of(1500));
        when(commissionRepository.countDeliveredItemsAtLeast(GUILD_BOARD_ID, CommissionType.HARVEST, Quality.GOOD)).thenReturn(new ItemQuantity(40));

        // when
        CommissionBoardUpgradeConditions conditions = commissionBoardUpgradeService
                .findNextUpgradeConditions(guildBoard, CommissionBoardUpgradeType.BOARD_TIER).orElseThrow();

        // then
        assertTrue(conditions.hasEnoughMoney());
        assertTrue(conditions.hasBoardTier());
        assertEquals(List.of(new CommissionBoardDeliveryProgress(GOOD_HARVEST, new ItemQuantity(40))), conditions.deliveryProgress());
        assertFalse(conditions.areAllMet());
    }

    @Test
    void upgradeBoard_throwsAndKeepsTheBoardWhenTheBankCannotPay() {
        // given
        doThrow(new NotEnoughBankMoneyException(GUILD_ID, MoneyValue.of(1000))).when(guildBankPort).withdraw(GUILD_ID, MoneyValue.of(1000));

        // when / then
        assertThrows(NotEnoughBankMoneyException.class,
                () -> commissionBoardUpgradeService.upgradeBoard(MANAGER, GUILD_BOARD_ID, CommissionBoardUpgradeType.HARVEST_SLOTS));
        assertEquals(1, guildBoard.getLevels().harvestSlots());
        verify(commissionBoardRepository, never()).save(any());
    }

    @Test
    void getMaxLevelAtBoardTier_stopsAtTheFirstStepThatNeedsAHigherBoardTier() {
        // given : le palier 2 est accessible au tier 1, le palier 3 demande le tier 2
        when(commissionBoardUpgradeRepository.findUpgradeStep(CommissionBoardUpgradeType.HARVEST_SLOTS, 3))
                .thenReturn(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(2000), 2, List.of())));

        // when
        int maxLevel = commissionBoardUpgradeService.getMaxLevelAtBoardTier(guildBoard, CommissionBoardUpgradeType.HARVEST_SLOTS);

        // then
        assertEquals(2, maxLevel);
    }
}
