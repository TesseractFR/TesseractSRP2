package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.exception.CustomItemNotAllowedInShopException;
import onl.tesseract.srp.market.domain.model.exception.GuildShopNotAllowedException;
import onl.tesseract.srp.market.domain.model.exception.ShopAlreadyExistsException;
import onl.tesseract.srp.market.domain.model.exception.ShopInForeignCampementException;
import onl.tesseract.srp.market.domain.model.exception.ShopInWildernessException;
import onl.tesseract.srp.market.domain.model.exception.ShopLimitReachedException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.TerritoryType;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopCreationServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId OTHER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final GuildId GUILD = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final ShopLocation LOCATION = new ShopLocation("world", 0, 64, 0);
    private static final MaterialName STONE = new MaterialName("STONE");
    private static final ShopId SHOP_ID = new ShopId(1);
    private static final ShopTerms TERMS = new ShopTerms(ShopMode.SELLING, MoneyValue.of(10));
    private static final PlayerGrade NOBLE = new PlayerGrade("Noble");
    private static final GuildRank VILLAGE = new GuildRank("VILLAGE");

    private ShopRepository shopRepository;
    private TerritoryPort territoryPort;
    private GuildShopPermissionPort guildShopPermissionPort;
    private PlayerRankPort playerRankPort;
    private GuildRankPort guildRankPort;
    private ShopLimitConfigPort shopLimitConfigPort;
    private CustomItemPort customItemPort;
    private ShopCreationService shopCreationService;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        territoryPort = mock(TerritoryPort.class);
        guildShopPermissionPort = mock(GuildShopPermissionPort.class);
        playerRankPort = mock(PlayerRankPort.class);
        guildRankPort = mock(GuildRankPort.class);
        shopLimitConfigPort = mock(ShopLimitConfigPort.class);
        customItemPort = mock(CustomItemPort.class);
        shopCreationService = new ShopCreationService(shopRepository, territoryPort, guildShopPermissionPort,
                new ShopQuotaService(shopRepository, playerRankPort, guildRankPort, shopLimitConfigPort), customItemPort);

        when(shopRepository.findByLocation(LOCATION)).thenReturn(Optional.empty());
        when(territoryPort.findTerritoryType(any())).thenReturn(Optional.empty());
        when(playerRankPort.getPlayerGrade(PLAYER)).thenReturn(NOBLE);
        when(guildRankPort.getGuildRank(GUILD)).thenReturn(VILLAGE);
        when(shopLimitConfigPort.findPlayerShopLimit(NOBLE)).thenReturn(Optional.of(new ShopLimit(2)));
        when(shopLimitConfigPort.findGuildShopLimit(VILLAGE)).thenReturn(Optional.of(new ShopLimit(5)));
    }

    private void givenCampementOf(PlayerId owner) {
        when(territoryPort.findTerritoryType(LOCATION.toChunkCoord())).thenReturn(Optional.of(TerritoryType.CAMPEMENT));
        when(territoryPort.findCampementOwner(LOCATION.toChunkCoord())).thenReturn(Optional.of(owner));
    }

    private void givenGuildTerritoryOf(GuildId guildId) {
        when(territoryPort.findTerritoryType(LOCATION.toChunkCoord())).thenReturn(Optional.of(TerritoryType.GUILD));
        when(territoryPort.findGuild(LOCATION.toChunkCoord())).thenReturn(Optional.of(guildId));
    }

    @Test
    void createShop_createsACampementShopOwnedByThePlayer() {
        // given
        givenCampementOf(PLAYER);

        // when
        shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS);

        // then
        verify(shopRepository).create(new ShopDraft(new PlayerShopOwner(PLAYER), LOCATION, STONE, TERMS));
    }

    @Test
    void createShop_createsAGuildShopForAManager() {
        // given
        givenGuildTerritoryOf(GUILD);
        when(guildShopPermissionPort.canManageShops(GUILD, PLAYER)).thenReturn(true);

        // when
        shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS);

        // then
        verify(shopRepository).create(new ShopDraft(new GuildShopOwner(GUILD), LOCATION, STONE, TERMS));
    }

    @Test
    void createShop_throwsInTheWilderness() {
        // when / then
        assertThrows(ShopInWildernessException.class, () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
        verify(shopRepository, never()).create(any());
    }

    @Test
    void createShop_throwsInTheCampementOfAnotherPlayer() {
        // given
        givenCampementOf(OTHER);

        // when / then
        assertThrows(ShopInForeignCampementException.class, () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
        verify(shopRepository, never()).create(any());
    }

    @Test
    void createShop_throwsOnTheTerritoryOfAGuildWhoseShopsThePlayerDoesNotManage() {
        // given
        givenGuildTerritoryOf(GUILD);

        // when / then
        assertThrows(GuildShopNotAllowedException.class, () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
    }

    @Test
    void createShop_throwsForACustomItem() {
        // given
        givenCampementOf(PLAYER);
        when(customItemPort.isCustomMaterial(STONE)).thenReturn(true);

        // when / then
        assertThrows(CustomItemNotAllowedInShopException.class, () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
    }

    @Test
    void createShop_throwsWhenTheChestIsAlreadyAShop() {
        // given
        Shop existingShop = new Shop(SHOP_ID, new PlayerShopOwner(PLAYER), LOCATION, STONE, TERMS);
        when(shopRepository.findByLocation(LOCATION)).thenReturn(Optional.of(existingShop));

        // when / then
        assertThrows(ShopAlreadyExistsException.class, () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
    }

    @Test
    void createShop_throwsWhenTheOwnerHasReachedItsLimit() {
        // given
        givenCampementOf(PLAYER);
        when(shopRepository.countByOwner(new PlayerShopOwner(PLAYER))).thenReturn(2);

        // when / then
        ShopLimitReachedException exception = assertThrows(ShopLimitReachedException.class,
                () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
        assertEquals(2, exception.getMaxShops());
    }

    @Test
    void createShop_throwsWhenTheGuildHasReachedItsLimit() {
        // given
        givenGuildTerritoryOf(GUILD);
        when(guildShopPermissionPort.canManageShops(GUILD, PLAYER)).thenReturn(true);
        when(shopRepository.countByOwner(new GuildShopOwner(GUILD))).thenReturn(5);

        // when / then
        ShopLimitReachedException exception = assertThrows(ShopLimitReachedException.class,
                () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
        assertEquals(5, exception.getMaxShops());
        verify(shopRepository, never()).create(any());
    }

    @Test
    void createShop_throwsWhenTheGradeHasNoConfiguredLimit() {
        // given
        givenCampementOf(PLAYER);
        when(shopLimitConfigPort.findPlayerShopLimit(NOBLE)).thenReturn(Optional.empty());

        // when / then
        ShopLimitReachedException exception = assertThrows(ShopLimitReachedException.class,
                () -> shopCreationService.createShop(PLAYER, LOCATION, STONE, TERMS));
        assertEquals(0, exception.getMaxShops());
        verify(shopRepository, never()).create(any());
    }
}
