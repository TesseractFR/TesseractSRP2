package onl.tesseract.srp.market.domain.model.auction;

/**
 * Annonces en cours d'un vendeur, et nombre d'annonces que son grade lui permet d'avoir en même temps.
 *
 * @param activeListings annonces en cours, expirées comprises tant qu'elles ne sont pas purgées
 * @param maxListings    annonces autorisées par le grade
 */
public record ListingQuota(int activeListings, int maxListings) {

    /** Vérifie qu'aucun nombre n'est négatif. */
    public ListingQuota {
        if (activeListings < 0 || maxListings < 0) {
            throw new IllegalArgumentException("Quota d'annonces négatif : " + activeListings + " / " + maxListings);
        }
    }

    /** @return {@code true} si le vendeur ne peut plus créer d'annonce */
    public boolean isReached() {
        return activeListings >= maxListings;
    }
}
