package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank;

/**
 * Partie de la configuration du marché qui fixe les limites selon le grade du joueur ou le rang de la guilde.
 * Un grade ou un rang absent de la configuration n'a droit à rien.
 */
public interface MarketLimitConfig {

    /** @return nombre de shops de campement autorisés pour ce grade */
    int getMaxShops(PlayerRank grade);

    /** @return nombre de shops de guilde autorisés pour ce rang de guilde */
    int getMaxShops(GuildRank guildRank);

    /** @return nombre d'annonces autorisées à l'hôtel des ventes pour ce grade */
    int getMaxListings(PlayerRank grade);
}
