package onl.tesseract.srp.market.adapter.serverside.yaml;

import lombok.NonNull;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.model.shop.ShopOwnerRank;

import java.util.Map;

/**
 * Configuration du marché lue dans {@code market.yml}. Les limites sont indexées par grade du joueur ou par rang
 * de la guilde.
 *
 * @param shopLimitsByGrade     shops de campement par grade
 * @param shopLimitsByGuildRank shops de guilde par rang de guilde
 */
public record MarketConfig(@NonNull Map<ShopOwnerRank, ShopLimit> shopLimitsByGrade,
                           @NonNull Map<ShopOwnerRank, ShopLimit> shopLimitsByGuildRank) {

    /** Fige les tables. */
    public MarketConfig {
        shopLimitsByGrade = Map.copyOf(shopLimitsByGrade);
        shopLimitsByGuildRank = Map.copyOf(shopLimitsByGuildRank);
    }
}
