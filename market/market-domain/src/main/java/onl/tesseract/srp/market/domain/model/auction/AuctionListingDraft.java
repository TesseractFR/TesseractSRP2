package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.exception.InvalidListingPriceException;

import java.time.Instant;

/**
 * Annonce validée mais pas encore enregistrée : c'est le dépôt qui lui attribue son identifiant.
 *
 * @param price prix demandé, strictement positif
 */
public record AuctionListingDraft(@NonNull PlayerId seller, @NonNull AuctionItem item, @NonNull MoneyValue price,
                                  @NonNull Instant expiresAt) {

    /** @throws InvalidListingPriceException si le prix est nul : il vient de la saisie du vendeur */
    public AuctionListingDraft {
        requirePositivePrice(price);
    }

    static void requirePositivePrice(MoneyValue price) {
        if (price.value().signum() <= 0) {
            throw new InvalidListingPriceException(price);
        }
    }
}
