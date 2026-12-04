package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.InvalidTradeQuantityException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughGuildMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughItemsToSellException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughShopSpaceException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughShopStockException;
import onl.tesseract.srp.market.domain.model.exception.OwnShopTradeException;
import onl.tesseract.srp.market.domain.model.exception.ShopOfferNotAvailableException;
import onl.tesseract.srp.market.domain.model.exception.ShopPriceChangedException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.ShopTrade;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import onl.tesseract.srp.market.domain.port.serverside.PlayerInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopStockPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopTradeServiceTest {

    private static final PlayerId OWNER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId CLIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final GuildId GUILD = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final ShopLocation LOCATION = new ShopLocation("world", 0, 64, 0);
    private static final MaterialName STONE = new MaterialName("STONE");
    private static final ShopId SHOP_ID = new ShopId(1);
    private static final MoneyValue SELLING_UNIT_PRICE = MoneyValue.of(10);
    private static final MoneyValue BUYING_UNIT_PRICE = MoneyValue.of(6);
    private static final MoneyValue FREE = MoneyValue.of(0);
    private static final ShopTerms SELLING = new ShopTerms(ShopMode.SELLING, SELLING_UNIT_PRICE);
    private static final ShopTerms BUYING = new ShopTerms(ShopMode.BUYING, BUYING_UNIT_PRICE);
    private static final ItemQuantity NO_ITEM = new ItemQuantity(0);
    private static final ItemQuantity ONE_ITEM = new ItemQuantity(1);
    private static final ItemQuantity ELEVEN_ITEMS = new ItemQuantity(11);
    private static final ItemQuantity SIXTEEN_ITEMS = new ItemQuantity(16);
    private static final ItemQuantity THIRTY_TWO_ITEMS = new ItemQuantity(32);

    private ShopRepository shopRepository;
    private ShopStockPort shopStockPort;
    private PlayerInventoryPort playerInventoryPort;
    private PlayerMoneyPort playerMoneyPort;
    private GuildBankPort guildBankPort;
    private GuildShopPermissionPort guildShopPermissionPort;
    private ShopTradeService shopTradeService;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        shopStockPort = mock(ShopStockPort.class);
        playerInventoryPort = mock(PlayerInventoryPort.class);
        playerMoneyPort = mock(PlayerMoneyPort.class);
        guildBankPort = mock(GuildBankPort.class);
        guildShopPermissionPort = mock(GuildShopPermissionPort.class);
        shopTradeService = new ShopTradeService(shopStockPort, playerInventoryPort, playerMoneyPort, guildBankPort,
                new ShopDirectoryService(shopRepository), new ShopAccessService(guildShopPermissionPort));

        when(shopStockPort.countItems(LOCATION, STONE)).thenReturn(new ItemQuantity(64));
        when(shopStockPort.getFreeSpace(LOCATION, STONE)).thenReturn(new ItemQuantity(64));
        when(playerInventoryPort.countItems(CLIENT, STONE)).thenReturn(new ItemQuantity(64));
        when(playerInventoryPort.getFreeSpace(CLIENT, STONE)).thenReturn(new ItemQuantity(64));
    }

    private void givenShop(Shop shop) {
        when(shopRepository.getById(SHOP_ID)).thenReturn(shop);
    }

    private static Shop playerShop(ShopTerms terms) {
        return new Shop(SHOP_ID, new PlayerShopOwner(OWNER), LOCATION, STONE, terms);
    }

    @Test
    void buy_movesTheItemsToTheClientAndTheMoneyToTheOwner() {
        // given : 32 pierres à 10 lys l'unité
        givenShop(playerShop(SELLING));

        // when
        ShopTrade trade = shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, THIRTY_TWO_ITEMS);

        // then
        assertEquals(new ShopTrade(SHOP_ID, STONE, THIRTY_TWO_ITEMS, MoneyValue.of(320)), trade);
        verify(playerMoneyPort).withdraw(CLIENT, MoneyValue.of(320));
        verify(shopStockPort).removeItems(LOCATION, STONE, THIRTY_TWO_ITEMS);
        verify(playerInventoryPort).giveItems(CLIENT, STONE, THIRTY_TWO_ITEMS);
        verify(playerMoneyPort).deposit(OWNER, MoneyValue.of(320));
    }

    @Test
    void buy_paysTheGuildBankForAGuildShop() {
        // given
        givenShop(new Shop(SHOP_ID, new GuildShopOwner(GUILD), LOCATION, STONE, SELLING));

        // when
        shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM);

        // then
        verify(guildBankPort).deposit(GUILD, MoneyValue.of(10));
    }

    @Test
    void buy_throwsAndMovesNothingWithoutEnoughStock() {
        // given
        givenShop(playerShop(SELLING));
        when(shopStockPort.countItems(LOCATION, STONE)).thenReturn(new ItemQuantity(10));

        // when / then
        assertThrows(NotEnoughShopStockException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ELEVEN_ITEMS));
        verify(playerMoneyPort, never()).withdraw(any(), any());
    }

    @Test
    void buy_throwsWhenTheInventoryOfTheClientIsFull() {
        // given
        givenShop(playerShop(SELLING));
        when(playerInventoryPort.getFreeSpace(CLIENT, STONE)).thenReturn(new ItemQuantity(0));

        // when / then
        assertThrows(NotEnoughInventorySpaceException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
    }

    @Test
    void buy_throwsAndMovesNoItemWhenTheClientCannotPay() {
        // given
        givenShop(playerShop(SELLING));
        doThrow(new NotEnoughPlayerMoneyException(CLIENT, SELLING_UNIT_PRICE)).when(playerMoneyPort).withdraw(CLIENT, SELLING_UNIT_PRICE);

        // when / then
        assertThrows(NotEnoughPlayerMoneyException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
        verify(shopStockPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void buy_throwsWhenTheShopDoesNotSell() {
        // given
        givenShop(playerShop(BUYING));

        // when / then
        assertThrows(ShopOfferNotAvailableException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
    }

    @Test
    void buy_throwsAndMovesNothingWhenTheOwnerRaisedThePrice() {
        // given : le client a vu 10 lys, le propriétaire est passé à 1000 lys
        givenShop(playerShop(new ShopTerms(ShopMode.SELLING, MoneyValue.of(1000))));

        // when / then
        assertThrows(ShopPriceChangedException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
        verify(playerMoneyPort, never()).withdraw(any(), any());
        verify(shopStockPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void buy_throwsForTheOwnerOfTheShop() {
        // given
        givenShop(playerShop(SELLING));

        // when / then
        assertThrows(OwnShopTradeException.class, () -> shopTradeService.buy(OWNER, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
    }

    @Test
    void buy_throwsWithoutAnyItem() {
        // given
        givenShop(playerShop(SELLING));

        // when / then
        assertThrows(InvalidTradeQuantityException.class, () -> shopTradeService.buy(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, NO_ITEM));
        verify(playerMoneyPort, never()).withdraw(any(), any());
        verify(shopStockPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void buy_givesTheItemsOfAFreeShop() {
        // given
        givenShop(playerShop(new ShopTerms(ShopMode.SELLING, FREE)));

        // when
        ShopTrade trade = shopTradeService.buy(CLIENT, SHOP_ID, FREE, SIXTEEN_ITEMS);

        // then
        assertEquals(0, trade.totalPrice().value().signum());
        verify(playerInventoryPort).giveItems(CLIENT, STONE, SIXTEEN_ITEMS);
    }

    @Test
    void sell_takesTheItemsGivenToAFreeShop() {
        // given
        givenShop(playerShop(new ShopTerms(ShopMode.BUYING, FREE)));

        // when
        ShopTrade trade = shopTradeService.sell(CLIENT, SHOP_ID, FREE, SIXTEEN_ITEMS);

        // then
        assertEquals(0, trade.totalPrice().value().signum());
        verify(shopStockPort).addItems(LOCATION, STONE, SIXTEEN_ITEMS);
    }

    @Test
    void sell_throwsAndMovesNothingWithoutAnyItem() {
        // given
        givenShop(playerShop(BUYING));

        // when / then
        assertThrows(InvalidTradeQuantityException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, NO_ITEM));
        verify(playerMoneyPort, never()).withdraw(any(), any());
        verify(playerInventoryPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void sell_throwsAndMovesNothingWhenTheGuildCannotAfford() {
        // given
        givenShop(new Shop(SHOP_ID, new GuildShopOwner(GUILD), LOCATION, STONE, BUYING));
        doThrow(new NotEnoughGuildMoneyException(GUILD, BUYING_UNIT_PRICE)).when(guildBankPort).withdraw(GUILD, BUYING_UNIT_PRICE);

        // when / then
        assertThrows(NotEnoughGuildMoneyException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM));
        verify(playerInventoryPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void sell_takesTheMoneyFromTheOwnerAndPaysTheClient() {
        // given : 16 pierres rachetées 6 lys l'unité
        givenShop(playerShop(BUYING));

        // when
        ShopTrade trade = shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, SIXTEEN_ITEMS);

        // then
        assertEquals(new ShopTrade(SHOP_ID, STONE, SIXTEEN_ITEMS, MoneyValue.of(96)), trade);
        verify(playerMoneyPort).withdraw(OWNER, MoneyValue.of(96));
        verify(playerInventoryPort).removeItems(CLIENT, STONE, SIXTEEN_ITEMS);
        verify(shopStockPort).addItems(LOCATION, STONE, SIXTEEN_ITEMS);
        verify(playerMoneyPort).deposit(CLIENT, MoneyValue.of(96));
    }

    @Test
    void sell_throwsAndMovesNothingWhenTheOwnerCannotAfford() {
        // given
        givenShop(playerShop(BUYING));
        doThrow(new NotEnoughPlayerMoneyException(OWNER, BUYING_UNIT_PRICE)).when(playerMoneyPort).withdraw(OWNER, BUYING_UNIT_PRICE);

        // when / then
        NotEnoughPlayerMoneyException exception = assertThrows(NotEnoughPlayerMoneyException.class,
                () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM));
        assertEquals(OWNER, exception.getPlayer());
        verify(playerInventoryPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void sell_throwsAndMovesNothingWhenTheShopDoesNotBuyBack() {
        // given
        givenShop(playerShop(SELLING));

        // when / then
        assertThrows(ShopOfferNotAvailableException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, SELLING_UNIT_PRICE, ONE_ITEM));
        verify(playerMoneyPort, never()).withdraw(any(), any());
        verify(playerInventoryPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void sell_throwsAndMovesNothingWhenTheOwnerLoweredThePrice() {
        // given : le client a vu 6 lys, le propriétaire est passé à 1 lys
        givenShop(playerShop(new ShopTerms(ShopMode.BUYING, MoneyValue.of(1))));

        // when / then
        assertThrows(ShopPriceChangedException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM));
        verify(playerMoneyPort, never()).withdraw(any(), any());
        verify(playerInventoryPort, never()).removeItems(any(), any(), any());
    }

    @Test
    void sell_throwsWhenTheChestIsFull() {
        // given
        givenShop(playerShop(BUYING));
        when(shopStockPort.getFreeSpace(LOCATION, STONE)).thenReturn(new ItemQuantity(0));

        // when / then
        assertThrows(NotEnoughShopSpaceException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM));
    }

    @Test
    void sell_throwsWhenTheClientDoesNotHaveTheItems() {
        // given
        givenShop(playerShop(BUYING));
        when(playerInventoryPort.countItems(CLIENT, STONE)).thenReturn(new ItemQuantity(15));

        // when / then
        assertThrows(NotEnoughItemsToSellException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, SIXTEEN_ITEMS));
    }

    @Test
    void sell_takesTheMoneyFromTheGuildBankForAGuildShop() {
        // given
        givenShop(new Shop(SHOP_ID, new GuildShopOwner(GUILD), LOCATION, STONE, BUYING));

        // when
        shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM);

        // then
        verify(guildBankPort).withdraw(GUILD, MoneyValue.of(6));
    }

    @Test
    void sell_throwsForAManagerOfTheGuildOnItsGuildShop() {
        // given
        givenShop(new Shop(SHOP_ID, new GuildShopOwner(GUILD), LOCATION, STONE, BUYING));
        when(guildShopPermissionPort.canManageShops(GUILD, CLIENT)).thenReturn(true);

        // when / then
        assertThrows(OwnShopTradeException.class, () -> shopTradeService.sell(CLIENT, SHOP_ID, BUYING_UNIT_PRICE, ONE_ITEM));
    }

    @Test
    void getTradeCapacity_comparesTheStockToTheSpaceOfTheBuyer() {
        // given
        givenShop(playerShop(SELLING));
        when(shopStockPort.countItems(LOCATION, STONE)).thenReturn(new ItemQuantity(40));
        when(playerInventoryPort.getFreeSpace(CLIENT, STONE)).thenReturn(new ItemQuantity(20));

        // when
        ShopTradeCapacity capacity = shopTradeService.getTradeCapacity(CLIENT, SHOP_ID);

        // then
        assertEquals(new ShopTradeCapacity(new ItemQuantity(40), new ItemQuantity(20)), capacity);
    }

    @Test
    void getTradeCapacity_comparesTheSpaceOfTheChestToTheItemsOfTheSeller() {
        // given
        givenShop(playerShop(BUYING));
        when(shopStockPort.getFreeSpace(LOCATION, STONE)).thenReturn(new ItemQuantity(100));
        when(playerInventoryPort.countItems(CLIENT, STONE)).thenReturn(new ItemQuantity(12));

        // when
        ShopTradeCapacity capacity = shopTradeService.getTradeCapacity(CLIENT, SHOP_ID);

        // then
        assertEquals(new ShopTradeCapacity(new ItemQuantity(100), new ItemQuantity(12)), capacity);
    }

    @Test
    void getAvailableQuantity_isTheStockOfASellingShop() {
        // given
        givenShop(playerShop(SELLING));
        when(shopStockPort.countItems(LOCATION, STONE)).thenReturn(new ItemQuantity(40));

        // when / then
        assertEquals(new ItemQuantity(40), shopTradeService.getAvailableQuantity(SHOP_ID));
    }

    @Test
    void getAvailableQuantity_isTheFreeSpaceOfABuyingShop() {
        // given
        givenShop(playerShop(BUYING));
        when(shopStockPort.getFreeSpace(LOCATION, STONE)).thenReturn(new ItemQuantity(100));

        // when / then
        assertEquals(new ItemQuantity(100), shopTradeService.getAvailableQuantity(SHOP_ID));
    }
}
