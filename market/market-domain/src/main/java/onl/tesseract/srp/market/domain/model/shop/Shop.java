package onl.tesseract.srp.market.domain.model.shop;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

import java.math.BigDecimal;

/**
 * Shop de campement ou de guilde : un coffre, simple ou double, qui vend ou rachète un item vanilla simple.
 * Son stock est le contenu du coffre ; le domaine le lit et le modifie par un port, il ne le garde pas.
 */
@Getter
public class Shop {
    private final ShopId id;
    private final ShopOwner owner;
    private final ShopLocation location;
    private final MaterialName material;
    private ShopTerms terms;

    public Shop(@NonNull ShopId id, @NonNull ShopOwner owner, @NonNull ShopLocation location, @NonNull MaterialName material,
                @NonNull ShopTerms terms) {
        this.id = id;
        this.owner = owner;
        this.location = location;
        this.material = material;
        this.terms = terms;
    }

    /** Remplace le mode et le prix. */
    public void changeTerms(@NonNull ShopTerms newTerms) {
        terms = newTerms;
    }

    /** @return prix de cette quantité d'items, au prix unitaire du shop */
    public MoneyValue priceFor(ItemQuantity quantity) {
        return new MoneyValue(terms.unitPrice().value().multiply(BigDecimal.valueOf(quantity.value())));
    }
}
