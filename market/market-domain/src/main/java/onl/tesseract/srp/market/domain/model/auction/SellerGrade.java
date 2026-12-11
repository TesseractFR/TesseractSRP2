package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;

/**
 * Grade d'un vendeur de l'hôtel des ventes, désigné par son nom : le marché ne connaît pas les grades du module
 * joueur, seulement le nombre d'annonces que la configuration leur donne.
 */
public record SellerGrade(@NonNull String name) {

    /** Vérifie que le nom est renseigné. */
    public SellerGrade {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un grade ne peut pas être vide");
        }
    }
}
