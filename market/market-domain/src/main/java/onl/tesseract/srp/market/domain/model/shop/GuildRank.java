package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;

/**
 * Rang d'une guilde, désigné par son nom : le marché ne connaît pas les rangs du module territoire, seulement la
 * limite de shops que la configuration leur donne.
 */
public record GuildRank(@NonNull String name) {

    /** Vérifie que le nom est renseigné. */
    public GuildRank {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un rang ne peut pas être vide");
        }
    }
}
