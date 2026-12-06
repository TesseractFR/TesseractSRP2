package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;

/**
 * Choix du formulaire de gestion d'un shop, avant leur validation par le domaine.
 *
 * @param unitPrice prix d'un item saisi, positif ou nul
 */
public record ShopManagementInput(int unitPrice, SignWood signWood) {
}
