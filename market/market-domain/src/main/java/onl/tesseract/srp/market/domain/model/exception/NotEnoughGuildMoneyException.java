package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.shop.GuildId;

/** La banque de la guilde n'a pas de quoi payer. */
@Getter
public final class NotEnoughGuildMoneyException extends MarketException {
    private final GuildId guildId;
    private final MoneyValue amount;

    public NotEnoughGuildMoneyException(GuildId guildId, MoneyValue amount) {
        super("La guilde " + guildId.value() + " ne peut pas payer " + amount.value() + " lys");
        this.guildId = guildId;
        this.amount = amount;
    }
}
