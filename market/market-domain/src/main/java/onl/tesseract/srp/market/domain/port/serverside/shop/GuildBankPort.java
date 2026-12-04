package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughGuildMoneyException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;

/** Port d'accès à la banque des guildes. */
public interface GuildBankPort {

    /**
     * Retire le montant de la banque de la guilde.
     *
     * @throws NotEnoughGuildMoneyException si la banque ne suffit pas : rien n'est retiré
     */
    void withdraw(GuildId guildId, MoneyValue amount);

    /** Verse le montant dans la banque de la guilde. */
    void deposit(GuildId guildId, MoneyValue amount);
}
