package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/** Un item custom ne se vend pas en shop : il se vend à l'hôtel des ventes. */
@Getter
public final class CustomItemNotAllowedInShopException extends MarketException {
    private final MaterialName material;

    public CustomItemNotAllowedInShopException(MaterialName material) {
        super("L'item " + material.value() + " est custom : il se vend à l'hôtel des ventes");
        this.material = material;
    }
}
