package onl.tesseract.srp.market.adapter.serverside.yaml;

import lombok.NonNull;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank;

import java.util.Map;

/**
 * Configuration du marché lue dans {@code market.yml}. Les limites sont indexées par grade du joueur ou par rang
 * de la guilde ; un grade ou un rang absent n'a droit à rien.
 *
 * @param maxShopsByGrade     shops de campement par grade
 * @param maxShopsByGuildRank shops de guilde par rang de guilde
 */
public record MarketConfig(@NonNull Map<PlayerRank, Integer> maxShopsByGrade, @NonNull Map<GuildRank, Integer> maxShopsByGuildRank) {

    /** Vérifie les valeurs qu'une modification du fichier peut rendre invalides, puis fige les tables. */
    public MarketConfig {
        requireNotNegative(maxShopsByGrade);
        requireNotNegative(maxShopsByGuildRank);
        maxShopsByGrade = Map.copyOf(maxShopsByGrade);
        maxShopsByGuildRank = Map.copyOf(maxShopsByGuildRank);
    }

    private static void requireNotNegative(Map<?, Integer> limits) {
        limits.forEach((rank, limit) -> {
            if (limit < 0) {
                throw new IllegalArgumentException("La limite de " + rank + " ne peut pas être négative : " + limit);
            }
        });
    }
}
