package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;

import java.util.Map;

/**
 * Items de récolte que les tableaux peuvent demander, et tirage des items selon leur rareté.
 *
 * @param harvestTiers     tier de chaque item de récolte, au moins 1
 * @param rarityWeights    poids de tirage par rareté
 * @param quantityByRarity quantité de base et variance par rareté
 */
public record CommissionCatalogConfig(Map<MaterialName, Integer> harvestTiers, Map<Rarity, Double> rarityWeights,
                                      Map<Rarity, CommissionRarityQuantity> quantityByRarity) {

    public CommissionCatalogConfig {
        harvestTiers.forEach((material, tier) -> {
            if (tier < 1) {
                throw new IllegalArgumentException("Le tier de " + material.value() + " vaut au moins 1 : " + tier);
            }
        });
        harvestTiers = Map.copyOf(harvestTiers);
        rarityWeights = Map.copyOf(rarityWeights);
        quantityByRarity = Map.copyOf(quantityByRarity);
    }

    /** @return poids de tirage de cette rareté, zéro si elle n'est pas configurée : ses items ne sont pas tirés */
    public double getRarityWeight(Rarity rarity) {
        return rarityWeights.getOrDefault(rarity, 0.0);
    }

    /** @return quantité de base et variance de cette rareté, {@link CommissionRarityQuantity#DEFAULT} si elle n'est pas configurée */
    public CommissionRarityQuantity getRarityQuantity(Rarity rarity) {
        return quantityByRarity.getOrDefault(rarity, CommissionRarityQuantity.DEFAULT);
    }
}
