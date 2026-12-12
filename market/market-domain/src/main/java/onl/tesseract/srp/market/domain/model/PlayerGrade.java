package onl.tesseract.srp.market.domain.model;

import lombok.NonNull;

/**
 * Grade d'un joueur, désigné par son nom : le marché ne connaît pas les grades du module joueur, seulement le nombre
 * de shops et d'annonces que la configuration leur donne.
 */
public record PlayerGrade(@NonNull String name) {

    /** Vérifie que le nom est renseigné. */
    public PlayerGrade {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un grade ne peut pas être vide");
        }
    }
}
