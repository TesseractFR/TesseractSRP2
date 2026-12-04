package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionTax;

import java.time.Duration;

/** Port d'accès aux paramètres de configuration de l'hôtel des ventes. */
public interface AuctionConfigRepository {
    /** @return durée d'une annonce avant son expiration */
    Duration getListingDuration();

    /** @return taxe progressive prélevée sur le vendeur */
    AuctionTax getTax();

    /** @return plafond du prix d'un parchemin, en pourcentage de la récompense de son contrat */
    int getScrollMaxPricePercent();
}
