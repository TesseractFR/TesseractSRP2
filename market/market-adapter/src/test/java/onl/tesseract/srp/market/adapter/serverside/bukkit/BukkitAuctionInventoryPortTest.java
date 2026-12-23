package onl.tesseract.srp.market.adapter.serverside.bukkit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.customitem.domain.model.PartialCustomItem;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BukkitAuctionInventoryPortTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final MaterialName TITANIUM = new MaterialName("TITANE");
    private static final CustomItemLot TITANIUM_LOT = createLot(16);
    private static final ContractScroll SCROLL = new ContractScroll(new ContractId(42));
    private static final onl.tesseract.srp.contract.domain.model.contract.ContractId SCROLL_CONTRACT_ID =
            new onl.tesseract.srp.contract.domain.model.contract.ContractId(42);

    private CustomItemService customItemService;
    private ContractScrollService contractScrollService;
    private BukkitAuctionInventoryPort bukkitAuctionInventoryPort;

    @BeforeEach
    void setUp() {
        customItemService = mock(CustomItemService.class);
        contractScrollService = mock(ContractScrollService.class);
        bukkitAuctionInventoryPort = new BukkitAuctionInventoryPort(customItemService, contractScrollService);
    }

    private static CustomItemLot createLot(int quantity) {
        return new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(quantity));
    }

    @Test
    void findCustomItemLotsByPlayer_returnsOneLotByMaterialAndQuality() {
        // given
        when(customItemService.getItemQuantities(PLAYER))
                .thenReturn(Map.of(new PartialCustomItem(TITANIUM, Quality.GOOD), new ItemQuantity(16)));

        // when / then
        assertEquals(List.of(TITANIUM_LOT), bukkitAuctionInventoryPort.findCustomItemLotsByPlayer(PLAYER));
    }

    @Test
    void hasItem_comparesTheLotWithTheQuantityOfTheInventory() {
        // given
        when(customItemService.getItemQuantity(PLAYER.value(), TITANIUM, Quality.GOOD)).thenReturn(16);

        // when / then
        assertTrue(bukkitAuctionInventoryPort.hasItem(PLAYER, TITANIUM_LOT));
        assertFalse(bukkitAuctionInventoryPort.hasItem(PLAYER, createLot(17)));
    }

    @Test
    void remove_takesTheLotOrTheScroll() {
        // when
        bukkitAuctionInventoryPort.remove(PLAYER, TITANIUM_LOT);
        bukkitAuctionInventoryPort.remove(PLAYER, SCROLL);

        // then
        verify(customItemService).removeItem(PLAYER.value(), TITANIUM, Quality.GOOD, 16);
        verify(contractScrollService).removeScroll(PLAYER, SCROLL_CONTRACT_ID);
    }

    @Test
    void give_addsTheLotOrTheScroll() {
        // when
        bukkitAuctionInventoryPort.give(PLAYER, TITANIUM_LOT);
        bukkitAuctionInventoryPort.give(PLAYER, SCROLL);

        // then
        verify(customItemService).addItem(PLAYER.value(), TITANIUM, Quality.GOOD, 16);
        verify(contractScrollService).giveScroll(PLAYER, SCROLL_CONTRACT_ID);
    }

    @Test
    void getMaxStackSize_isAFullStackForAnItemRemovedFromTheConfiguration() {
        // when / then
        assertEquals(64, bukkitAuctionInventoryPort.getMaxStackSize(TITANIUM));
    }
}
