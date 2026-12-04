package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/** Shop validé mais pas encore enregistré : c'est le dépôt qui lui attribue son identifiant. */
public record ShopDraft(@NonNull ShopOwner owner, @NonNull ShopLocation location, @NonNull MaterialName material,
                        @NonNull ShopTerms terms) {
}
