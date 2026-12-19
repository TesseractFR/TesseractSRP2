package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.ShopManagementNotAllowedException;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopManagementServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId OTHER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final ShopLocation LOCATION = new ShopLocation("world", 0, 64, 0);
    private static final MaterialName STONE = new MaterialName("STONE");
    private static final ShopTerms TERMS = new ShopTerms(ShopMode.SELLING, MoneyValue.of(10));
    private static final ShopTerms NEW_TERMS = new ShopTerms(ShopMode.SELLING, MoneyValue.of(30));
    private static final ShopId SHOP_ID = new ShopId(1);
    private static final ShopId UNKNOWN_SHOP_ID = new ShopId(2);

    private ShopRepository shopRepository;
    private ShopManagementService shopManagementService;
    private Shop shop;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        GuildShopPermissionPort guildShopPermissionPort = mock(GuildShopPermissionPort.class);
        shopManagementService = new ShopManagementService(shopRepository, new ShopDirectoryService(shopRepository),
                new ShopAccessService(guildShopPermissionPort));
        shop = new Shop(SHOP_ID, new PlayerShopOwner(PLAYER), LOCATION, STONE, TERMS);
        when(shopRepository.getById(SHOP_ID)).thenReturn(shop);
        when(shopRepository.getById(UNKNOWN_SHOP_ID)).thenThrow(new ShopNotFoundException(UNKNOWN_SHOP_ID));
    }

    @Test
    void changeTerms_savesTheNewTermsForTheOwner() {
        // when
        shopManagementService.changeTerms(PLAYER, SHOP_ID, NEW_TERMS);

        // then
        assertEquals(NEW_TERMS, shop.getTerms());
        verify(shopRepository).save(shop);
    }

    @Test
    void changeTerms_throwsAndKeepsTheTermsForAPlayerWhoDoesNotManageTheShop() {
        // when / then
        assertThrows(ShopManagementNotAllowedException.class, () -> shopManagementService.changeTerms(OTHER, SHOP_ID, NEW_TERMS));
        assertEquals(TERMS, shop.getTerms());
        verify(shopRepository, never()).save(any());
    }

    @Test
    void changeTerms_throwsWhenTheShopDoesNotExist() {
        // when / then
        assertThrows(ShopNotFoundException.class, () -> shopManagementService.changeTerms(PLAYER, UNKNOWN_SHOP_ID, NEW_TERMS));
    }

    @Test
    void deleteShop_deletesTheShopOfItsOwner() {
        // when
        shopManagementService.deleteShop(PLAYER, SHOP_ID);

        // then
        verify(shopRepository).deleteById(SHOP_ID);
    }

    @Test
    void deleteShop_throwsForAPlayerWhoDoesNotManageTheShop() {
        // when / then
        assertThrows(ShopManagementNotAllowedException.class, () -> shopManagementService.deleteShop(OTHER, SHOP_ID));
        verify(shopRepository, never()).deleteById(any());
    }

    @Test
    void deleteShop_throwsWhenTheShopDoesNotExist() {
        // when / then
        assertThrows(ShopNotFoundException.class, () -> shopManagementService.deleteShop(PLAYER, UNKNOWN_SHOP_ID));
    }
}
