package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;

/** Le propriétaire a atteint son nombre de shops : par grade au campement, par rang pour une guilde. */
@Getter
public final class ShopLimitReachedException extends MarketException {
    private final ShopOwner owner;
    private final int maxShops;

    public ShopLimitReachedException(ShopOwner owner, int maxShops) {
        super("Le propriétaire " + owner + " a déjà ses " + maxShops + " shops");
        this.owner = owner;
        this.maxShops = maxShops;
    }
}
