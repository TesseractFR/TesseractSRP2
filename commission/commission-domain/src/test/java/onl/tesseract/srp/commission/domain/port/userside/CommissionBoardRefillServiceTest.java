package onl.tesseract.srp.commission.domain.port.userside;

import java.util.Map;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionQualityWeights;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.commission.CommissionCatalogItem;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDraft;
import onl.tesseract.srp.commission.domain.model.commission.CommissionId;
import onl.tesseract.srp.commission.domain.model.commission.CommissionItem;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionCatalogRepository;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionConfigRepository;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionRepository;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommissionBoardRefillServiceTest {

    private static final CommissionBoardId GUILD_BOARD_ID = new CommissionBoardId(1);
    private static final CommissionBoardId SPAWN_BOARD_ID = new CommissionBoardId(2);
    private static final GuildId GUILD_ID = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final CommissionId COMMISSION_ID = new CommissionId(100);
    private static final MaterialName WOOD = new MaterialName("BOIS");
    private static final MaterialName STONE = new MaterialName("PIERRE");
    private static final MaterialName TITANIUM = new MaterialName("TITANE");

    private static CommissionBoard guildBoard(CommissionBoardLevels levels) {
        return new GuildCommissionBoard(GUILD_BOARD_ID, GUILD_ID, levels, new UsageTaxRate(25));
    }

    private static CommissionBoard spawnBoard() {
        return new SpawnCommissionBoard(SPAWN_BOARD_ID, 6);
    }

    private static Commission commission(CommissionBoardId boardId, int deliveredQuantity) {
        return new Commission(COMMISSION_ID, boardId, CommissionBoardPart.PUBLIC, CommissionType.HARVEST, new CommissionItem(WOOD, Quality.NORMAL), new ItemQuantity(10),
                new ItemQuantity(deliveredQuantity), MoneyValue.of(100));
    }

    private CommissionRepository commissionRepository;
    private CommissionConfigRepository commissionConfigRepository;
    private CommissionCatalogRepository commissionCatalogRepository;
    private RandomGenerator random;
    private CommissionBoardRefillService commissionBoardRefillService;

    @BeforeEach
    void setUp() {
        commissionRepository = mock(CommissionRepository.class);
        commissionConfigRepository = mock(CommissionConfigRepository.class);
        commissionCatalogRepository = mock(CommissionCatalogRepository.class);
        random = mock(RandomGenerator.class);
        commissionBoardRefillService = new CommissionBoardRefillService(commissionRepository, commissionConfigRepository,
                commissionCatalogRepository, random);

        when(commissionCatalogRepository.getUnitValue(any(), any())).thenReturn(MoneyValue.of(2));
        when(commissionConfigRepository.getSpawnRewardRate()).thenReturn(0.5);
        when(commissionConfigRepository.getQualityWeights()).thenReturn(new CommissionQualityWeights(Map.of(Quality.POOR, 1.0)));
        when(commissionConfigRepository.getQuantityRate(any())).thenReturn(QuantityRate.NEUTRAL);
        when(random.nextDouble()).thenReturn(0.0);
    }

    @SuppressWarnings("unchecked")
    private List<CommissionDraft> captureNewCommissions() {
        ArgumentCaptor<List<CommissionDraft>> newCommissions = ArgumentCaptor.forClass(List.class);
        verify(commissionRepository).replaceCommissions(any(), newCommissions.capture());
        return newCommissions.getValue();
    }

    @SuppressWarnings("unchecked")
    private List<CommissionId> captureRemovedCommissions() {
        ArgumentCaptor<List<CommissionId>> removedCommissions = ArgumentCaptor.forClass(List.class);
        verify(commissionRepository).replaceCommissions(removedCommissions.capture(), any());
        return removedCommissions.getValue();
    }

    @Test
    void refillBoard_fillsOneSlotPerTypeAndPartOnANewGuildBoard() {
        // given
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then : récolte et artisanat, sur la partie publique et sur la partie guilde
        List<CommissionDraft> newCommissions = captureNewCommissions();
        assertEquals(4, newCommissions.size());
        assertEquals(2, newCommissions.stream().filter(draft -> draft.part() == CommissionBoardPart.GUILD).count());
    }

    @Test
    void refillBoard_neverDrawsAnItemAboveTheTierOfTheBoard() {
        // given
        when(commissionCatalogRepository.findCatalogItemsByType(any()))
                .thenReturn(List.of(new CommissionCatalogItem(TITANIUM, 2, 100, new ItemQuantity(10), 0), new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.material().equals(WOOD)));
    }

    @Test
    void refillBoard_drawsTheMinimalQualityWithTheConfiguredWeights() {
        // given : seule la qualité exceptionnelle a un poids
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));
        when(commissionConfigRepository.getQualityWeights()).thenReturn(new CommissionQualityWeights(Map.of(Quality.EXCEPTIONAL, 1.0)));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.minimalQuality() == Quality.EXCEPTIONAL));
    }

    @Test
    void refillBoard_appliesTheQuantityRateOfTheDrawnQuality() {
        // given : 40 items demandés de base, et un quart seulement en qualité exceptionnelle
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(40), 0)));
        when(commissionConfigRepository.getQualityWeights()).thenReturn(new CommissionQualityWeights(Map.of(Quality.EXCEPTIONAL, 1.0)));
        when(commissionConfigRepository.getQuantityRate(Quality.EXCEPTIONAL)).thenReturn(new QuantityRate(0.25));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.quantity().value() == 10));
    }

    @Test
    void refillBoard_fillsTheHarvestAndCraftSlotsSeparately() {
        // given : deux slots de récolte et un d'artisanat, dans chacune des deux parties
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(new CommissionBoardLevels(1, 1, 1, 2, 1, 0)));

        // then
        List<CommissionDraft> newCommissions = captureNewCommissions();
        assertEquals(4, newCommissions.stream().filter(draft -> draft.type() == CommissionType.HARVEST).count());
        assertEquals(2, newCommissions.stream().filter(draft -> draft.type() == CommissionType.CRAFT).count());
    }

    @Test
    void refillBoard_appliesTheSpawnRewardRate() {
        // given : 10 items à 2 lys, payés à moitié au spawn
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(spawnBoard());

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.reward().value().compareTo(BigDecimal.TEN) == 0));
    }

    @Test
    void refillBoard_appliesTheMoneyBonusOfTheBoard() {
        // given : 10 items à 2 lys, avec un bonus d'argent de 10 % au niveau 2
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(10), 0)));
        when(commissionConfigRepository.getMoneyBonusRate(2)).thenReturn(0.1);

        // when
        commissionBoardRefillService.refillBoard(guildBoard(new CommissionBoardLevels(1, 1, 1, 1, 1, 2)));

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.reward().equals(MoneyValue.of(22))));
    }

    @Test
    void refillBoard_paysAtLeastOneLys() {
        // given : 1 item à 1 lys, payé à 40 % au spawn, soit 0,4 lys
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(1), 0)));
        when(commissionCatalogRepository.getUnitValue(any(), any())).thenReturn(MoneyValue.of(1));
        when(commissionConfigRepository.getSpawnRewardRate()).thenReturn(0.4);

        // when
        commissionBoardRefillService.refillBoard(spawnBoard());

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.reward().equals(MoneyValue.of(1))));
    }

    @Test
    void refillBoard_replacesACompletedCommission() {
        // given : seule la liste de récolte publique a déjà une commission, terminée
        when(commissionRepository.findCommissionsByBoard(GUILD_BOARD_ID)).thenReturn(List.of(commission(GUILD_BOARD_ID, 10)));
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(STONE, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then
        assertEquals(List.of(COMMISSION_ID), captureRemovedCommissions());
    }

    @Test
    void refillBoard_neverReplacesACommissionInProgress() {
        // given : un slot par type ; la récolte publique a une commission en cours, l'artisanat aucune
        when(commissionRepository.findCommissionsByBoard(SPAWN_BOARD_ID)).thenReturn(List.of(commission(SPAWN_BOARD_ID, 3)));
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(STONE, 1, 1, new ItemQuantity(10), 0)));

        // when
        commissionBoardRefillService.refillBoard(new SpawnCommissionBoard(SPAWN_BOARD_ID, 1));

        // then : seule la liste d'artisanat est complétée, rien n'est retiré
        assertEquals(List.of(), captureRemovedCommissions());
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.type() == CommissionType.CRAFT));
    }

    @Test
    void refillBoard_changesNothingOnAFullBoard() {
        // given : un slot par type, chaque liste a déjà sa commission en cours
        Commission harvestCommission = commission(SPAWN_BOARD_ID, 3);
        Commission craftCommission = new Commission(new CommissionId(101), SPAWN_BOARD_ID, CommissionBoardPart.PUBLIC, CommissionType.CRAFT,
                new CommissionItem(STONE, Quality.NORMAL), new ItemQuantity(10), new ItemQuantity(0), MoneyValue.of(100));
        when(commissionRepository.findCommissionsByBoard(SPAWN_BOARD_ID)).thenReturn(List.of(harvestCommission, craftCommission));

        // when
        commissionBoardRefillService.refillBoard(new SpawnCommissionBoard(SPAWN_BOARD_ID, 1));

        // then
        verify(commissionRepository, never()).replaceCommissions(any(), any());
    }

    @Test
    void refillBoard_leavesASlotEmptyWhenNoItemIsAllowed() {
        // given : seul un item d'artisanat existe, la récolte n'a rien à proposer
        when(commissionCatalogRepository.findCatalogItemsByType(CommissionType.CRAFT)).thenReturn(List.of(new CommissionCatalogItem(STONE, 1, 1, new ItemQuantity(10), 0)));
        when(commissionCatalogRepository.findCatalogItemsByType(CommissionType.HARVEST)).thenReturn(List.of());

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then
        assertTrue(captureNewCommissions().stream().allMatch(draft -> draft.type() == CommissionType.CRAFT));
    }
    @Test
    void refillBoard_drawsTheQuantityAroundTheBaseOfTheItem() {
        // given : base 50, variance 50 % donne [25 ; 75]
        when(commissionCatalogRepository.findCatalogItemsByType(any())).thenReturn(List.of(new CommissionCatalogItem(WOOD, 1, 1, new ItemQuantity(50), 50)));
        when(random.nextInt(25, 76)).thenReturn(75);

        // when
        commissionBoardRefillService.refillBoard(guildBoard(CommissionBoardLevels.GUILD_BOARD_START));

        // then : la récompense suit la quantité tirée, à 2 lys l'unité
        assertTrue(captureNewCommissions().stream()
                .allMatch(draft -> draft.quantity().value() == 75 && draft.reward().value().compareTo(BigDecimal.valueOf(150)) == 0));
    }
}
