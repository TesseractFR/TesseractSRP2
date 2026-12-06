package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.commission.CommissionCatalogItem;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

import java.util.List;
import java.util.Map;

/** Port d'accès au catalogue des items que les commissions peuvent demander, et à leur valeur. */
public interface CommissionCatalogRepository {
    /** @return items que ce type de commission peut demander, tous avec un prix ; liste vide si aucun */
    List<CommissionCatalogItem> findCatalogItemsByType(CommissionType commissionType);

    /**
     * @return valeur d'une unité de l'item à la qualité indiquée
     * @throws RuntimeException si aucune valeur n'est configurée pour l'item : les items du catalogue en ont toujours une
     */
    MoneyValue getUnitValue(MaterialName material, Quality quality);

    /**
     * @return tier de chaque item du catalogue pour ce type, vide si aucun ; une commission en cours peut demander un
     * item absent, retiré de la configuration ou des recettes depuis sa génération
     */
    Map<MaterialName, Integer> findAllItemTiersByType(CommissionType commissionType);
}
