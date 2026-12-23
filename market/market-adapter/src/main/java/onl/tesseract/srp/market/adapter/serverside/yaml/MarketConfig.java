package onl.tesseract.srp.market.adapter.serverside.yaml;

import lombok.NonNull;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.auction.AuctionDeposit;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;

import java.time.Duration;
import java.util.Map;

/**
 * Configuration du marché lue dans {@code market.yml}. Les limites sont indexées par grade du joueur ou par rang
 * de la guilde.
 *
 * @param shopLimitsByGrade     shops de campement par grade
 * @param shopLimitsByGuildRank shops de guilde par rang de guilde
 * @param listingDuration       durée d'une annonce de l'hôtel des ventes
 * @param listingLimitsByGrade  annonces de l'hôtel des ventes par grade
 * @param auctionDeposit        coût de dépôt d'une annonce, par stack
 * @param auctionTax            taxe prélevée sur le vendeur à la vente
 */
public record MarketConfig(@NonNull Map<PlayerGrade, ShopLimit> shopLimitsByGrade,
                           @NonNull Map<GuildRank, ShopLimit> shopLimitsByGuildRank,
                           @NonNull Duration listingDuration,
                           @NonNull Map<PlayerGrade, ListingLimit> listingLimitsByGrade,
                           @NonNull AuctionDeposit auctionDeposit,
                           @NonNull AuctionTax auctionTax) {

    /** Vérifie la durée des annonces, puis fige les tables. */
    public MarketConfig {
        if (listingDuration.isZero() || listingDuration.isNegative()) {
            throw new IllegalArgumentException("La durée d'une annonce doit être strictement positive : " + listingDuration);
        }
        shopLimitsByGrade = Map.copyOf(shopLimitsByGrade);
        shopLimitsByGuildRank = Map.copyOf(shopLimitsByGuildRank);
        listingLimitsByGrade = Map.copyOf(listingLimitsByGrade);
    }
}
