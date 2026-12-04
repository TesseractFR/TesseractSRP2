package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Shop de campement : il appartient à un joueur, et l'argent va sur son solde. */
public record PlayerShopOwner(@NonNull PlayerId player) implements ShopOwner {
}
