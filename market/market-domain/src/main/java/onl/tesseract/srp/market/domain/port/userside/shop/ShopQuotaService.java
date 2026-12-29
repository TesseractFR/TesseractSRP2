package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopQuota;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;

import java.util.Optional;

/** Compte les shops d'un propriétaire et ceux auxquels il a droit. */
public class ShopQuotaService {
    private final ShopRepository shopRepository;
    private final PlayerRankPort playerRankPort;
    private final GuildRankPort guildRankPort;
    private final ShopLimitConfigPort shopLimitConfigPort;

    public ShopQuotaService(ShopRepository shopRepository, PlayerRankPort playerRankPort, GuildRankPort guildRankPort,
                            ShopLimitConfigPort shopLimitConfigPort) {
        this.shopRepository = shopRepository;
        this.playerRankPort = playerRankPort;
        this.guildRankPort = guildRankPort;
        this.shopLimitConfigPort = shopLimitConfigPort;
    }

    /**
     * Un joueur a droit aux shops de son grade, une guilde à ceux de son rang. Un grade ou un rang absent de la
     * configuration n'a droit à aucun shop.
     */
    public ShopQuota getQuota(ShopOwner owner) {
        Optional<ShopLimit> shopLimit = switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) ->
                    shopLimitConfigPort.findPlayerShopLimit(playerRankPort.getPlayerGrade(ownerPlayer));
            case GuildShopOwner(GuildId guildId) -> shopLimitConfigPort.findGuildShopLimit(guildRankPort.getGuildRank(guildId));
        };
        return new ShopQuota(shopRepository.countByOwner(owner), shopLimit.orElse(ShopLimit.NONE).value());
    }
}
