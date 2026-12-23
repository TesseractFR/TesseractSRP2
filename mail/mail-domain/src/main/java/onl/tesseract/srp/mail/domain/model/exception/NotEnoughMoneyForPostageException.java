package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** L'expéditeur n'a pas assez de lys pour payer les frais de port de sa lettre. */
@Getter
public final class NotEnoughMoneyForPostageException extends MailException {
    private final PlayerId player;
    private final MoneyValue postage;

    public NotEnoughMoneyForPostageException(PlayerId player, MoneyValue postage) {
        super("Le joueur " + player.value() + " ne peut pas payer " + postage.value() + " lys de frais de port");
        this.player = player;
        this.postage = postage;
    }
}
