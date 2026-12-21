package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.MailId;

/** Le joueur essaie d'ouvrir ou de supprimer une lettre adressée à un autre. */
@Getter
public final class MailNotOwnedException extends MailException {
    private final PlayerId player;
    private final MailId mailId;

    public MailNotOwnedException(PlayerId player, MailId mailId) {
        super("La lettre " + mailId.value() + " n'est pas adressée au joueur " + player.value());
        this.player = player;
        this.mailId = mailId;
    }
}
