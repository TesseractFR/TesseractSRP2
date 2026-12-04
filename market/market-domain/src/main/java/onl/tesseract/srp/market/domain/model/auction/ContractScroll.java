package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;

/**
 * Parchemin de contrat. Il ne porte que l'identifiant de son contrat : le module contrat fait foi.
 *
 * @param contractId identifiant du contrat dans le module contrat
 */
public record ContractScroll(@NonNull ContractId contractId) implements AuctionItem {
}
