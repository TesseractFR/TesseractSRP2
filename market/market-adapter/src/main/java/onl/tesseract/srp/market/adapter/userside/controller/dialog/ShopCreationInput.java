package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;

/**
 * Choix du formulaire de création d'un shop, avant leur validation par le domaine.
 *
 * @param unitPrice prix d'un item saisi, positif ou nul
 */
public record ShopCreationInput(ShopMode mode, int unitPrice, SignWood signWood) {
}
