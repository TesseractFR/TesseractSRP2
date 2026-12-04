package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShopAccessServiceTest {

    private static final PlayerId OWNER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId OTHER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final GuildId GUILD = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final ShopLocation LOCATION = new ShopLocation("world", 0, 64, 0);
    private static final ShopTerms TERMS = new ShopTerms(ShopMode.SELLING, MoneyValue.of(10));

    private GuildShopPermissionPort guildShopPermissionPort;
    private ShopAccessService shopAccessService;

    @BeforeEach
    void setUp() {
        guildShopPermissionPort = mock(GuildShopPermissionPort.class);
        shopAccessService = new ShopAccessService(guildShopPermissionPort);
    }

    @Test
    void canManage_allowsOnlyTheOwnerOfACampementShop() {
        // given
        Shop shop = new Shop(new ShopId(1), new PlayerShopOwner(OWNER), LOCATION, new MaterialName("STONE"), TERMS);

        // when / then
        assertTrue(shopAccessService.canManage(OWNER, shop));
        assertFalse(shopAccessService.canManage(OTHER, shop));
    }

    @Test
    void canManage_allowsTheManagersOfTheGuildOnAGuildShop() {
        // given
        Shop shop = new Shop(new ShopId(1), new GuildShopOwner(GUILD), LOCATION, new MaterialName("STONE"), TERMS);
        when(guildShopPermissionPort.canManageShops(GUILD, OWNER)).thenReturn(true);

        // when / then
        assertTrue(shopAccessService.canManage(OWNER, shop));
        assertFalse(shopAccessService.canManage(OTHER, shop));
    }
}
