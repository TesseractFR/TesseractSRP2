package onl.tesseract.srp.market.adapter.mapper;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.bukkit.Material;

import java.util.Optional;

/**
 * Convertit le matériau d'un item vanilla, au sens du domaine, en matériau Bukkit. Hors du serverside : les ports Bukkit
 * s'en servent comme l'affichage des shops côté joueur.
 */
public final class MaterialMapper {

    private MaterialMapper() {
    }

    /** @return le matériau Bukkit de ce nom, celui que le shop a enregistré à sa création */
    public static Material toMaterial(MaterialName material) {
        return Material.valueOf(material.value());
    }

    /**
     * @return le matériau Bukkit de ce nom, ou {@link Optional#empty()} si cette version de Minecraft ne le connaît
     * plus : un menu qui liste de nombreux shops l'utilise pour écarter le shop au lieu de ne pas s'ouvrir
     */
    public static Optional<Material> findMaterial(MaterialName material) {
        return Optional.ofNullable(Material.getMaterial(material.value()));
    }
}
