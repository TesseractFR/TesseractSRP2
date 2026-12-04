package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.market.domain.model.shop.ShopOwner;

/** Port d'accès au nombre de shops autorisés, qui dépend du grade du joueur ou du rang de la guilde. */
public interface ShopLimitPort {
    /** @return nombre de shops que ce propriétaire peut avoir */
    int getShopLimit(ShopOwner owner);
}
