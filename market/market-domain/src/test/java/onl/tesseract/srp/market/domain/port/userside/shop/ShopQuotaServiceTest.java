package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.model.shop.ShopQuota;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShopQuotaServiceTest {
    private static final PlayerShopOwner PLAYER = new PlayerShopOwner(new PlayerId(UUID.randomUUID()));
    private static final GuildShopOwner GUILD = new GuildShopOwner(new GuildId(UUID.randomUUID()));
    private static final PlayerGrade NOBLE = new PlayerGrade("Noble");
    private static final GuildRank VILLAGE = new GuildRank("VILLAGE");

    private ShopRepository shopRepository;
    private ShopLimitConfigPort shopLimitConfigPort;
    private ShopQuotaService shopQuotaService;

    @BeforeEach
    void setUp() {
        shopRepository = mock(ShopRepository.class);
        shopLimitConfigPort = mock(ShopLimitConfigPort.class);
        PlayerRankPort playerRankPort = mock(PlayerRankPort.class);
        GuildRankPort guildRankPort = mock(GuildRankPort.class);
        when(playerRankPort.getPlayerGrade(PLAYER.player())).thenReturn(NOBLE);
        when(guildRankPort.getGuildRank(GUILD.guildId())).thenReturn(VILLAGE);
        shopQuotaService = new ShopQuotaService(shopRepository, playerRankPort, guildRankPort, shopLimitConfigPort);
    }

    @Test
    void getQuota_usesTheGradeOfAPlayer() {
        when(shopRepository.countByOwner(PLAYER)).thenReturn(1);
        when(shopLimitConfigPort.findPlayerShopLimit(NOBLE)).thenReturn(Optional.of(new ShopLimit(2)));

        assertEquals(new ShopQuota(1, 2), shopQuotaService.getQuota(PLAYER));
    }

    @Test
    void getQuota_usesTheRankOfAGuild() {
        when(shopRepository.countByOwner(GUILD)).thenReturn(3);
        when(shopLimitConfigPort.findGuildShopLimit(VILLAGE)).thenReturn(Optional.of(new ShopLimit(5)));

        assertEquals(new ShopQuota(3, 5), shopQuotaService.getQuota(GUILD));
    }

    @Test
    void getQuota_allowsNoShopWhenTheGradeIsNotConfigured() {
        when(shopLimitConfigPort.findPlayerShopLimit(NOBLE)).thenReturn(Optional.empty());

        assertEquals(new ShopQuota(0, 0), shopQuotaService.getQuota(PLAYER));
    }
}
