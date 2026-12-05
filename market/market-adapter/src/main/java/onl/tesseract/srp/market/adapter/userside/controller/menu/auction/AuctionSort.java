package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionListing;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.function.Function;

/** Ordres d'affichage des annonces de l'hôtel des ventes, dans l'ordre où le bouton de tri les propose. */
public enum AuctionSort {
    MOST_RECENT("Plus récentes"),
    PRICE_ASCENDING("Prix croissant"),
    PRICE_DESCENDING("Prix décroissant"),
    NAME("Nom (A à Z)"),
    ENDING_SOON("Expirent bientôt");

    private final String label;

    AuctionSort(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * La base attribue les identifiants dans l'ordre de création : le plus grand est l'annonce la plus récente.
     *
     * @param itemNames nom affiché de l'objet d'une annonce, pour le tri par nom
     */
    public Comparator<AuctionListing> getComparator(Function<AuctionListing, String> itemNames) {
        Comparator<AuctionListing> byPrice = Comparator.comparing(AuctionSort::getPrice);
        return switch (this) {
            case MOST_RECENT -> Comparator.comparingLong((AuctionListing listing) -> listing.id().value()).reversed();
            case PRICE_ASCENDING -> byPrice;
            case PRICE_DESCENDING -> byPrice.reversed();
            case NAME -> Comparator.comparing(itemNames).thenComparing(byPrice);
            case ENDING_SOON -> Comparator.comparing(AuctionListing::expiresAt);
        };
    }

    /** @return le tri suivant, en revenant au premier après le dernier */
    public AuctionSort next() {
        return values()[(ordinal() + 1) % values().length];
    }

    private static BigDecimal getPrice(AuctionListing listing) {
        return listing.price().value();
    }
}
