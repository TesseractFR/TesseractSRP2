package onl.tesseract.srp.market.domain.port.userside.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;

/** Calcule la taxe de l'hôtel des ventes, pour l'annoncer au vendeur avant qu'il mette en vente. */
public class AuctionTaxService {
    private final AuctionConfigRepository auctionConfigRepository;

    public AuctionTaxService(AuctionConfigRepository auctionConfigRepository) {
        this.auctionConfigRepository = auctionConfigRepository;
    }

    /** @return le prix, la taxe due dessus et le gain du vendeur */
    public TaxedSale computeTaxedSale(@NonNull MoneyValue price) {
        return auctionConfigRepository.getTax().applyTo(price);
    }
}
