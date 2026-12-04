package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;

/** Port d'accès aux droits des membres d'une guilde sur ses shops. */
public interface GuildShopPermissionPort {
    /** @return {@code true} si le joueur peut créer, modifier et supprimer les shops de la guilde */
    boolean canManageShops(GuildId guildId, PlayerId player);
}
