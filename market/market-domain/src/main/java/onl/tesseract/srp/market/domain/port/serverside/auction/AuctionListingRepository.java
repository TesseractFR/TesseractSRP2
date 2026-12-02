package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ListingId;

import java.util.List;
import java.util.Optional;

/** Port de persistance des annonces de l'hôtel des ventes. */
public interface AuctionListingRepository {
    /** Enregistre une annonce neuve et la renvoie avec son identifiant. */
    AuctionListing create(AuctionListingDraft draft);

    /** @return l'annonce, ou {@link Optional#empty()} si elle n'existe plus */
    Optional<AuctionListing> findById(ListingId listingId);

    /** @return toutes les annonces, liste vide si aucune */
    List<AuctionListing> findAll();

    /** @return les annonces du vendeur, liste vide si aucune */
    List<AuctionListing> findAllBySeller(PlayerId seller);

    /** @return nombre d'annonces du vendeur */
    int countBySeller(PlayerId seller);

    /** Supprime l'annonce. Ne fait rien si elle n'existe plus. */
    void delete(ListingId listingId);
}
