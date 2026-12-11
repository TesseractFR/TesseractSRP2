package onl.tesseract.srp.job.domain.model;

import lombok.NonNull;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;

import java.util.Objects;

/**
 * Item récolté par un métier, avec l'XP fixe qu'il rapporte à chaque proc de loot.
 *
 * @param value le nom du matériau (celui de l'item custom)
 * @param xp    l'XP gagnée quand l'item tombe, avant les bonus d'XP du joueur
 */
public record Material(@NonNull String value, XPAmount xp) {

    public Material {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un matériau de métier ne peut pas être vide");
        }
        Objects.requireNonNull(xp, "xp");
    }
}
