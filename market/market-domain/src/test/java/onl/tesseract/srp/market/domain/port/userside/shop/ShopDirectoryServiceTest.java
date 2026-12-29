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
    void findShopsGroupByMaterial_groupsTheShopsOfEachItem() {
        // given
        MaterialName stoneMaterial = new MaterialName("STONE");
        MaterialName dirtMaterial = new MaterialName("DIRT");
        Shop playerStone = new Shop(new ShopId(1), PLAYER_OWNER, new ShopLocation("world", 0, 64, 0), stoneMaterial, TERMS);
        Shop dirt = new Shop(new ShopId(2), PLAYER_OWNER, new ShopLocation("world", 1, 64, 0), dirtMaterial, TERMS);
        Shop guildStone = new Shop(new ShopId(3), GUILD_OWNER, new ShopLocation("guilds", 0, 64, 0), stoneMaterial, TERMS);
        when(shopRepository.findAll()).thenReturn(List.of(playerStone, dirt, guildStone));

        // when
        Map<MaterialName, List<Shop>> shopsByMaterial = shopDirectoryService.findShopsGroupByMaterial();

        // then
        assertEquals(List.of(playerStone, guildStone), shopsByMaterial.get(stoneMaterial));
        assertEquals(List.of(dirt), shopsByMaterial.get(dirtMaterial));
    }

    @Test
    void findShopsByOwner_returnsOnlyTheShopsOfTheOwner() {
        // given
        MaterialName material = new MaterialName("STONE");
        Shop playerShop = new Shop(new ShopId(1), PLAYER_OWNER, new ShopLocation("world", 0, 64, 0), material, TERMS);
        Shop guildShop = new Shop(new ShopId(2), GUILD_OWNER, new ShopLocation("guilds", 0, 64, 0), material, TERMS);
        when(shopRepository.findAll()).thenReturn(List.of(playerShop, guildShop));

        // when / then
        assertEquals(List.of(playerShop), shopDirectoryService.findShopsByOwner(PLAYER_OWNER));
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
