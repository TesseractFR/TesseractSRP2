package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Le joueur a atteint son nombre d'annonces, fixé par son grade. */
@Getter
public final class ListingLimitReachedException extends MarketException {
    private final transient PlayerId player;
    private final int maxListings;

    public ListingLimitReachedException(PlayerId player, int maxListings) {
        super("Le joueur " + player.value() + " a déjà ses " + maxListings + " annonces");
        this.player = player;
        this.maxListings = maxListings;
    }
}
