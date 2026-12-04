package onl.tesseract.srp.market.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;

/** Port d'accès au solde des joueurs. */
public interface PlayerMoneyPort {

    /**
     * Retire le montant du solde du joueur.
     *
     * @throws NotEnoughPlayerMoneyException si le solde ne suffit pas : rien n'est retiré
     */
    void withdraw(PlayerId player, MoneyValue amount);

    /** Verse le montant sur le solde du joueur. */
    void deposit(PlayerId player, MoneyValue amount);
}
