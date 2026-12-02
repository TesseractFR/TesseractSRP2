package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.ContractId;

/** Prix d'un parchemin au-dessus de son plafond, une part de la récompense de son contrat. */
@Getter
public final class ScrollPriceAboveCapException extends MarketException {
    private final transient ContractId contractId;
    private final transient MoneyValue maxPrice;

    public ScrollPriceAboveCapException(ContractId contractId, MoneyValue maxPrice) {
        super("Le parchemin du contrat " + contractId.value() + " se vend au plus " + maxPrice.value() + " lys");
        this.contractId = contractId;
        this.maxPrice = maxPrice;
    }
}
