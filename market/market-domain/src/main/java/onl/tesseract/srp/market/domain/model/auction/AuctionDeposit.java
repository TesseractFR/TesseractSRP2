package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.math.BigDecimal;

/**
 * Coût de dépôt d'une annonce, payé par le vendeur à la mise en vente et jamais rendu : une annonce à un prix
 * que personne ne paiera coûte quelque chose à son vendeur.
 *
 * @param pricePerStack montant payé pour chaque stack mis en vente
 */
public record AuctionDeposit(@NonNull MoneyValue pricePerStack) {

    /** @return le dépôt dû pour ce nombre de stacks */
    public MoneyValue computeFor(int stackCount) {
        return new MoneyValue(pricePerStack.value().multiply(BigDecimal.valueOf(stackCount)));
    }
}
