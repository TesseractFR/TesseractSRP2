package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionDeposit;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;

import java.time.Duration;

/** Port d'accès aux paramètres de configuration de l'hôtel des ventes. */
public interface AuctionConfigRepository {
    /** @return durée d'une annonce avant son expiration */
    Duration getListingDuration();

    /** @return taxe prélevée sur le vendeur à la vente */
    AuctionTax getTax();

    /** @return coût de dépôt payé par le vendeur à la mise en vente */
    AuctionDeposit getDeposit();
}
