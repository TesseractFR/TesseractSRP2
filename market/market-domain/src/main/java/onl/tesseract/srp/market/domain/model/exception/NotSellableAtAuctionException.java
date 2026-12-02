package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/** Seuls les items custom et les parchemins de contrat se vendent à l'hôtel des ventes. */
@Getter
public final class NotSellableAtAuctionException extends MarketException {
    private final transient MaterialName material;

    public NotSellableAtAuctionException(MaterialName material) {
        super("L'item " + material.value() + " n'est pas custom : il se vend en shop");
        this.material = material;
    }
}
