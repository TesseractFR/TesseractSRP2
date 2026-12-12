package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;

import java.util.Optional;

/** Port d'accès aux limites de shops de la configuration, par grade de joueur et par rang de guilde. */
public interface ShopLimitConfigPort {

    /** @return la limite des shops de campement pour ce grade, ou {@link Optional#empty()} s'il n'est pas configuré */
    Optional<ShopLimit> findPlayerShopLimit(PlayerGrade grade);

    /** @return la limite des shops de guilde pour ce rang, ou {@link Optional#empty()} s'il n'est pas configuré */
    Optional<ShopLimit> findGuildShopLimit(GuildRank guildRank);
}
