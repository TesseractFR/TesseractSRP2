package onl.tesseract.srp.job.domain.model;

import java.util.Optional;
import java.util.Set;

/**
 * Items qu'un métier peut récolter.
 *
 * @param materials les items du métier
 */
public record Products(Set<Material> materials) {

    public Products {
        materials = Set.copyOf(materials);
    }

    /**
     * Cherche un item du métier par son nom.
     *
     * @param name le nom du matériau
     * @return l'item, ou vide si le métier ne le récolte pas
     */
    public Optional<Material> findByName(String name) {
        return materials.stream()
                .filter(material -> material.value().equals(name))
                .findFirst();
    }
}
