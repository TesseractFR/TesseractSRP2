package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/** Prix d'annonce nul : une annonce se vend au moins 1 lys. */
@Getter
public final class InvalidListingPriceException extends MarketException {
    private final transient MoneyValue price;

    public InvalidListingPriceException(MoneyValue price) {
        super("Prix d'annonce invalide : " + price.value());
        this.price = price;
    }
}
