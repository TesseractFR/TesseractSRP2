package onl.tesseract.srp.market.adapter.userside.controller.dialog;

/**
 * Valeurs saisies dans le formulaire de mise en vente.
 *
 * @param quantity nombre d'items mis en vente
 * @param price    prix demandé pour le lot, en lys
 */
public record ListingInput(int quantity, int price) {
}
