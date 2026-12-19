package onl.tesseract.srp.customitem.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.customitem.domain.model.CustomItem;

/** Fait tomber des items custom dans le monde. */
public interface ItemDropPort {

    /**
     * Fait tomber un exemplaire de l'item au sol. N'importe quel joueur peut le ramasser.
     *
     * @param customItem l'item
     * @param coordinate la position où il tombe
     */
    void dropCustomItem(CustomItem customItem, Coordinate coordinate);
}
