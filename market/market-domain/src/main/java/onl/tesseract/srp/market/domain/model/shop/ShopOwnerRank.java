package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;

/**
 * Grade d'un joueur ou rang d'une guilde, désigné par son nom : le marché ne connaît pas les grades et les rangs des
 * modules joueur et territoire, seulement la limite de shops que la configuration leur donne.
 */
public record ShopOwnerRank(@NonNull String name) {

    /** Vérifie que le nom est renseigné. */
    public ShopOwnerRank {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un grade ou d'un rang ne peut pas être vide");
        }
    }
}
