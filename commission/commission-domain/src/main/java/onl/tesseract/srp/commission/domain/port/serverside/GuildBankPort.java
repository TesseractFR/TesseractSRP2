package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.exception.NotEnoughBankMoneyException;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/** Port d'accès à la banque des guildes, pour payer les améliorations. */
public interface GuildBankPort {
    /**
     * @return solde de la banque de la guilde
     * @throws IllegalArgumentException si la guilde n'existe pas
     */
    MoneyValue getBankBalance(GuildId guildId);

    /**
     * Retire le montant de la banque de la guilde.
     *
     * @throws NotEnoughBankMoneyException si la banque n'a pas assez de lys : rien n'est retiré
     * @throws IllegalArgumentException si la guilde n'existe pas
     */
    void withdraw(GuildId guildId, MoneyValue amount);
}
