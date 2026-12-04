package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Le joueur n'a pas de quoi payer. */
@Getter
public final class NotEnoughPlayerMoneyException extends MarketException {
    private final PlayerId player;
    private final MoneyValue amount;

    public NotEnoughPlayerMoneyException(PlayerId player, MoneyValue amount) {
        super("Le joueur " + player.value() + " ne peut pas payer " + amount.value() + " lys");
        this.player = player;
        this.amount = amount;
    }
}
