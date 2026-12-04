package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;

/** Dit qui gère un shop : son propriétaire au campement, les gestionnaires des shops de la guilde pour les siens. */
public class ShopAccessService {
    private final GuildShopPermissionPort guildShopPermissionPort;

    public ShopAccessService(GuildShopPermissionPort guildShopPermissionPort) {
        this.guildShopPermissionPort = guildShopPermissionPort;
    }

    /** @return {@code true} si le joueur peut ouvrir le coffre, modifier et supprimer le shop */
    public boolean canManage(PlayerId player, Shop shop) {
        return switch (shop.getOwner()) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> ownerPlayer.equals(player);
            case GuildShopOwner(GuildId guildId) -> guildShopPermissionPort.canManageShops(guildId, player);
        };
    }
}
