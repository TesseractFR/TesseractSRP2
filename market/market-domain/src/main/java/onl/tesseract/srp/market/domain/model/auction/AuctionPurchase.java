package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;

/**
 * Achat d'une annonce, pour en informer l'acheteur et le vendeur.
 *
 * @param sale                    prix de l'annonce, taxe et gain du vendeur
 * @param deliveredToRetrievalBox {@code true} si l'objet est allé dans la boîte de retrait, faute de place dans l'inventaire
 */
public record AuctionPurchase(@NonNull AuctionListing listing, @NonNull TaxedSale sale, boolean deliveredToRetrievalBox) {

    /** Vérifie que la vente porte sur le prix de l'annonce. */
    public AuctionPurchase {
        if (sale.price().value().compareTo(listing.price().value()) != 0) {
            throw new IllegalArgumentException("La vente à " + sale.price().value() + " ne correspond pas au prix de l'annonce "
                    + listing.price().value());
        }
    }
}
