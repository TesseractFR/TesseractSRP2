package onl.tesseract.srp.market.adapter.serverside.bukkit;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.bukkit.Material;

/** Convertit le matériau d'un item vanilla, au sens du domaine, en matériau Bukkit. */
public final class MaterialMapper {

    private MaterialMapper() {
    }

    /** @return le matériau Bukkit de ce nom, celui que le shop a enregistré à sa création */
    public static Material toMaterial(MaterialName material) {
        return Material.valueOf(material.value());
    }
}
