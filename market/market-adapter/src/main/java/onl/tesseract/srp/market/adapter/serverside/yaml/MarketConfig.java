package onl.tesseract.srp.market.adapter.serverside.yaml;

import lombok.NonNull;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank;

import java.time.Duration;
import java.util.Map;

/**
 * Configuration du marché lue dans {@code market.yml}. Les limites sont indexées par grade du joueur ou par rang
 * de la guilde ; un grade ou un rang absent n'a droit à rien.
 *
 * @param maxShopsByGrade       shops de campement par grade
 * @param maxShopsByGuildRank   shops de guilde par rang de guilde
 * @param listingDuration       durée d'une annonce de l'hôtel des ventes
 * @param maxListingsByGrade    annonces de l'hôtel des ventes par grade
 * @param auctionTax            taxe progressive de l'hôtel des ventes
 * @param scrollMaxPricePercent plafond du prix d'un parchemin, en pourcentage de sa récompense
 */
public record MarketConfig(@NonNull Map<PlayerRank, Integer> maxShopsByGrade, @NonNull Map<GuildRank, Integer> maxShopsByGuildRank,
                           @NonNull Duration listingDuration, @NonNull Map<PlayerRank, Integer> maxListingsByGrade,
                           @NonNull AuctionTax auctionTax, int scrollMaxPricePercent) {

    /** Vérifie les valeurs qu'une modification du fichier peut rendre invalides, puis fige les tables. */
    public MarketConfig {
        if (listingDuration.isZero() || listingDuration.isNegative()) {
            throw new IllegalArgumentException("La durée d'une annonce doit être strictement positive : " + listingDuration);
        }
        if (scrollMaxPricePercent < 1 || scrollMaxPricePercent > 100) {
            throw new IllegalArgumentException("Le plafond des parchemins est entre 1 et 100 % : " + scrollMaxPricePercent);
        }
        requireNotNegative(maxShopsByGrade);
        requireNotNegative(maxShopsByGuildRank);
        requireNotNegative(maxListingsByGrade);
        maxShopsByGrade = Map.copyOf(maxShopsByGrade);
        maxShopsByGuildRank = Map.copyOf(maxShopsByGuildRank);
        maxListingsByGrade = Map.copyOf(maxListingsByGrade);
    }

    private static void requireNotNegative(Map<?, Integer> limits) {
        limits.forEach((rank, limit) -> {
            if (limit < 0) {
                throw new IllegalArgumentException("La limite de " + rank + " ne peut pas être négative : " + limit);
            }
        });
    }
}
