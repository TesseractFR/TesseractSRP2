package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/** Port d'accès à la banque des guildes, pour payer les améliorations. */
public interface GuildBankPort {
    /**
     * @return solde de la banque de la guilde, en lys
     * @throws IllegalArgumentException si la guilde n'existe pas
     */
    int getBankBalance(GuildId guildId);

    /**
     * Retire le montant de la banque de la guilde.
     *
     * @return {@code false} si la banque n'a pas assez de lys : rien n'est retiré
     * @throws IllegalArgumentException si la guilde n'existe pas
     */
    boolean withdrawFromBank(GuildId guildId, MoneyValue amount);
}
