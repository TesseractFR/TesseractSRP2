package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;

/** Port d'accès au rang des guildes, qui limite leurs shops. */
public interface GuildRankPort {

    /** @return le rang actuel de la guilde */
    GuildRank getGuildRank(GuildId guildId);
}
