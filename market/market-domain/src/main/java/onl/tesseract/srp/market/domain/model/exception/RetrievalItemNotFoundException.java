package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;

/** L'objet n'est plus dans la boîte de retrait. */
@Getter
public final class RetrievalItemNotFoundException extends MarketException {
    private final transient RetrievalItemId itemId;

    public RetrievalItemNotFoundException(RetrievalItemId itemId) {
        super("L'objet " + itemId.value() + " n'est plus dans la boîte de retrait");
        this.itemId = itemId;
    }
}
