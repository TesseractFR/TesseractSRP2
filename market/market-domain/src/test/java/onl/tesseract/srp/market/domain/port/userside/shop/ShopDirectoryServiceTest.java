package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShopDirectoryServiceTest {

    private static final PlayerShopOwner PLAYER_OWNER = new PlayerShopOwner(new PlayerId(UUID.randomUUID()));
    private static final GuildShopOwner GUILD_OWNER = new GuildShopOwner(new GuildId(UUID.randomUUID()));
    private static final ShopTerms TERMS = new ShopTerms(ShopMode.SELLING, MoneyValue.of(10));

    private ShopRepository shopRepository;
    private ShopDirectoryService shopDirectoryService;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        shopDirectoryService = new ShopDirectoryService(shopRepository);
    }

    @Test
    void findShopsGroupByOwner_groupsTheShopsOfEachOwner() {
        // given
        Shop stone = new Shop(new ShopId(1), PLAYER_OWNER, new ShopLocation("world", 0, 64, 0), new MaterialName("STONE"), TERMS);
        Shop dirt = new Shop(new ShopId(2), PLAYER_OWNER, new ShopLocation("world", 1, 64, 0), new MaterialName("DIRT"), TERMS);
        Shop sand = new Shop(new ShopId(3), GUILD_OWNER, new ShopLocation("guilds", 0, 64, 0), new MaterialName("SAND"), TERMS);
        when(shopRepository.findAll()).thenReturn(List.of(stone, dirt, sand));

        // when
        Map<ShopOwner, List<Shop>> shopsByOwner = shopDirectoryService.findShopsGroupByOwner();

        // then
        assertEquals(List.of(stone, dirt), shopsByOwner.get(PLAYER_OWNER));
        assertEquals(List.of(sand), shopsByOwner.get(GUILD_OWNER));
    }

    @Test
    void getById_throwsWhenTheShopDoesNotExist() {
        // given
        ShopId shopId = new ShopId(1);
        when(shopRepository.getById(shopId)).thenThrow(new ShopNotFoundException(shopId));

        // when / then
        assertThrows(ShopNotFoundException.class, () -> shopDirectoryService.getById(shopId));
    }

    @Test
    void findShopByLocation_returnsTheShopOfTheChest() {
        // given
        ShopLocation location = new ShopLocation("world", 0, 64, 0);
        Shop shop = new Shop(new ShopId(1), PLAYER_OWNER, location, new MaterialName("STONE"), TERMS);
        when(shopRepository.findByLocation(location)).thenReturn(Optional.of(shop));

        // when / then
        assertEquals(Optional.of(shop), shopDirectoryService.findShopByLocation(location));
    }
}
