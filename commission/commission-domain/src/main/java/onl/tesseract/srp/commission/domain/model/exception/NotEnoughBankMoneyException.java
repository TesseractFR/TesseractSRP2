package onl.tesseract.srp.commission.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/** La banque de la guilde n'a pas de quoi payer l'amélioration. */
@Getter
public final class NotEnoughBankMoneyException extends CommissionException {
    private final transient GuildId guildId;
    private final transient MoneyValue cost;

    public NotEnoughBankMoneyException(GuildId guildId, MoneyValue cost) {
        super("La banque de la guilde " + guildId.value() + " ne peut pas payer " + cost.value() + " lys");
        this.guildId = guildId;
        this.cost = cost;
    }
}
