package onl.tesseract.srp.customitem.domain.port.userside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.ItemTag;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.model.PartialCustomItem;
import onl.tesseract.srp.customitem.domain.model.Rarity;
import onl.tesseract.srp.customitem.domain.port.serverside.CustomItemRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.CustumMaterialRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.InventoryRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.ItemDropPort;
import onl.tesseract.srp.customitem.domain.port.serverside.MoneyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomItemServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final MaterialName WOOD = new MaterialName("BOIS");
    private static final MaterialName STONE = new MaterialName("PIERRE");

    private static final CustomMaterial SILVER_FEATHER = new CustomMaterial(new MaterialName("PLUME_ARGENTEE"),
            new MaterialName("Plume argentée"), new ItemTag("tesseract:plume_argentee"), Rarity.COMMON);

    private InventoryRepository inventoryRepository;
    private ItemDropPort itemDropPort;
    private CustomItemService customItemService;

    @BeforeEach
    void setUp() {
        CustumMaterialRepository custumMaterialRepository = mock(CustumMaterialRepository.class);
        when(custumMaterialRepository.findAll()).thenReturn(Set.of(SILVER_FEATHER));
        inventoryRepository = mock(InventoryRepository.class);
        itemDropPort = mock(ItemDropPort.class);
        customItemService = new CustomItemService(custumMaterialRepository, inventoryRepository,
                mock(CustomItemRepository.class), mock(MoneyRepository.class), itemDropPort);
    }

    private void givenOwnedItems(Map<PartialCustomItem, ItemQuantity> ownedItems) {
        when(inventoryRepository.getItemQuantities(PLAYER)).thenReturn(ownedItems);
    }

    @Test
    void getItemQuantitiesAtLeast_sumsTheQualitiesAtLeastTheRequestedOne() {
        // given : du bois de qualité inférieure, égale et supérieure à celle demandée
        givenOwnedItems(Map.of(
                new PartialCustomItem(WOOD, Quality.POOR), new ItemQuantity(4),
                new PartialCustomItem(WOOD, Quality.NORMAL), new ItemQuantity(3),
                new PartialCustomItem(WOOD, Quality.EXCEPTIONAL), new ItemQuantity(2)));
        PartialCustomItem normalWood = new PartialCustomItem(WOOD, Quality.NORMAL);

        // when
        Map<PartialCustomItem, ItemQuantity> quantities = customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(normalWood));

        // then
        assertEquals(Map.of(normalWood, new ItemQuantity(5)), quantities);
    }

    @Test
    void getItemQuantitiesAtLeast_ignoresTheOtherMaterials() {
        // given
        givenOwnedItems(Map.of(
                new PartialCustomItem(WOOD, Quality.GOOD), new ItemQuantity(6),
                new PartialCustomItem(STONE, Quality.GOOD), new ItemQuantity(9)));
        PartialCustomItem goodWood = new PartialCustomItem(WOOD, Quality.GOOD);

        // when
        Map<PartialCustomItem, ItemQuantity> quantities = customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(goodWood));

        // then
        assertEquals(new ItemQuantity(6), quantities.get(goodWood));
    }

    @Test
    void getItemQuantitiesAtLeast_givesZeroForAnItemThePlayerDoesNotOwn() {
        // given : le joueur n'a que du bois de qualité trop basse, et pas de pierre
        givenOwnedItems(Map.of(new PartialCustomItem(WOOD, Quality.POOR), new ItemQuantity(4)));
        PartialCustomItem goodWood = new PartialCustomItem(WOOD, Quality.GOOD);
        PartialCustomItem stone = new PartialCustomItem(STONE, Quality.POOR);

        // when
        Map<PartialCustomItem, ItemQuantity> quantities = customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(goodWood, stone));

        // then
        assertEquals(Map.of(goodWood, new ItemQuantity(0), stone, new ItemQuantity(0)), quantities);
    }

    @Test
    void getItemQuantitiesAtLeast_countsEachRequestedQualitySeparately() {
        // given : deux demandes du même matériau à deux qualités différentes
        givenOwnedItems(Map.of(
                new PartialCustomItem(WOOD, Quality.NORMAL), new ItemQuantity(3),
                new PartialCustomItem(WOOD, Quality.VERY_GOOD), new ItemQuantity(2)));
        PartialCustomItem normalWood = new PartialCustomItem(WOOD, Quality.NORMAL);
        PartialCustomItem veryGoodWood = new PartialCustomItem(WOOD, Quality.VERY_GOOD);

        // when
        Map<PartialCustomItem, ItemQuantity> quantities = customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(normalWood, veryGoodWood));

        // then
        assertEquals(Map.of(normalWood, new ItemQuantity(5), veryGoodWood, new ItemQuantity(2)), quantities);
    }

    @Test
    void getItemQuantitiesAtLeast_readsTheInventoryOnce() {
        // given
        givenOwnedItems(Map.of());

        // when
        customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(
                new PartialCustomItem(WOOD, Quality.POOR), new PartialCustomItem(STONE, Quality.POOR)));

        // then
        verify(inventoryRepository, times(1)).getItemQuantities(PLAYER);
    }

    @Test
    void getItemQuantitiesAtLeast_givesAnEmptyMapWhenNoItemIsRequested() {
        // given
        givenOwnedItems(Map.of(new PartialCustomItem(WOOD, Quality.POOR), new ItemQuantity(4)));

        // when
        Map<PartialCustomItem, ItemQuantity> quantities = customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of());

        // then
        assertEquals(Map.of(), quantities);
    }

    @Test
    void getItemQuantityAtLeast_givesTheSameQuantityAsTheGroupedCount() {
        // given
        givenOwnedItems(Map.of(
                new PartialCustomItem(WOOD, Quality.POOR), new ItemQuantity(4),
                new PartialCustomItem(WOOD, Quality.GOOD), new ItemQuantity(3)));
        PartialCustomItem normalWood = new PartialCustomItem(WOOD, Quality.NORMAL);

        // when
        ItemQuantity quantity = customItemService.getItemQuantityAtLeast(PLAYER, WOOD, Quality.NORMAL);

        // then
        assertEquals(customItemService.getItemQuantitiesAtLeast(PLAYER, Set.of(normalWood)).get(normalWood), quantity);
        assertEquals(new ItemQuantity(3), quantity);
    }

    @Test
    void dropCustomItem_dropsTheCustomItemWithItsQualityAtTheCoordinate() {
        // given
        Coordinate coordinate = new Coordinate(1.5, 64, 2.5, new ChunkCoord(0, 0, "anterra"));

        // when
        customItemService.dropCustomItem(SILVER_FEATHER.name(), Quality.GOOD, coordinate);

        // then
        verify(itemDropPort).dropCustomItem(new CustomItem(SILVER_FEATHER, Quality.GOOD), coordinate);
    }
}
