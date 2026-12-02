package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;

import java.time.Instant;

/**
 * Annonce de l'hôtel des ventes : un joueur vend un objet à prix fixe jusqu'à son expiration.
 *
 * @param price prix demandé, strictement positif
 */
public record AuctionListing(@NonNull ListingId id, @NonNull PlayerId seller, @NonNull AuctionItem item, @NonNull MoneyValue price,
                             @NonNull Instant expiresAt) {

    /** Vérifie que le prix est strictement positif, ce que la mise en vente garantit. */
    public AuctionListing {
        AuctionListingDraft.requirePositivePrice(price);
    }

    /** @return {@code true} si l'annonce a atteint sa date d'expiration */
    public boolean isExpiredAt(@NonNull Instant now) {
        return !now.isBefore(expiresAt);
    }
}
