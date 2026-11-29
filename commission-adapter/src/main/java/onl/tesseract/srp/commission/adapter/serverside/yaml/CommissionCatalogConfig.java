package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;

import java.util.Map;

/** Partie de la configuration des commissions qui sert à construire le catalogue. */
public interface CommissionCatalogConfig {
    /** @return les items de récolte que les tableaux peuvent demander, avec leur tier ; table vide si aucun */
    Map<MaterialName, Integer> findAllHarvestTiers();

    /**
     * @return quantité de base et variance d'un item de cette rareté,
     * {@link CommissionRarityQuantity#DEFAULT} si elle n'est pas configurée
     */
    CommissionRarityQuantity getRarityQuantity(Rarity rarity);

    /** @return poids de tirage d'un item de cette rareté, zéro si elle n'est pas configurée */
    double getRarityWeight(Rarity rarity);
}
