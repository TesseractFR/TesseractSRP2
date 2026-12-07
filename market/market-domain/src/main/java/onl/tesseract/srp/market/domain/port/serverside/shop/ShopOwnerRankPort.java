package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.ShopOwnerRank;

/** Port d'accès au grade des joueurs et au rang des guildes qui possèdent des shops. */
public interface ShopOwnerRankPort {

    /** @return le grade actuel du joueur */
    ShopOwnerRank getPlayerGrade(PlayerId player);

    /** @return le rang actuel de la guilde */
    ShopOwnerRank getGuildRank(GuildId guildId);
}
