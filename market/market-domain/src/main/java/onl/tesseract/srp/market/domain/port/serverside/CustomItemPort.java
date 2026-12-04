package onl.tesseract.srp.market.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.item.MaterialName;

/** Port d'accès aux items custom du module customItem. */
public interface CustomItemPort {
    /** @return {@code true} si le matériau est un item custom */
    boolean isCustomMaterial(MaterialName material);
}
