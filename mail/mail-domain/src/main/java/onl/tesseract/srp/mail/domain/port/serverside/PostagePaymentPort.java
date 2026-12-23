package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;

/** Port de paiement des frais de port par l'expéditeur d'une lettre. */
public interface PostagePaymentPort {

    /**
     * Débite les frais de port.
     *
     * @throws NotEnoughMoneyForPostageException si le joueur n'a pas assez de lys, rien n'est alors débité
     */
    void withdraw(PlayerId player, MoneyValue postage);

    /** Rend au joueur des frais de port débités pour une lettre qui n'est pas partie. */
    void refund(PlayerId player, MoneyValue postage);
}
