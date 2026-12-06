package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.commission.CommissionItem;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

import java.util.Map;
import java.util.Set;

/** Port de consultation et de retrait des matériaux des joueurs. */
public interface PlayerMaterialPort {
    /** @return nombre d'unités du matériau dont la qualité est au moins celle demandée */
    ItemQuantity countAtLeast(PlayerId player, MaterialName material, Quality minimalQuality);

    /** @return nombre d'unités des matériaux dont la qualité est au moins celle demandée,
     * permet de ne faire qu'une lecture d'inventaire par joueur*/
    Map<CommissionItem,ItemQuantity> countAtLeast(PlayerId playerId, Set<CommissionItem> items);


    /**
     * Retire la quantité demandée parmi les unités dont la qualité est au moins celle demandée,
     * en commençant par les qualités les plus basses. L'appelant vérifie au préalable
     * que le joueur possède cette quantité : s'il en a moins, tout ce qu'il a est retiré, sans erreur.
     */
    void removeAtLeast(PlayerId player, MaterialName material, Quality minimalQuality, ItemQuantity quantity);
}
