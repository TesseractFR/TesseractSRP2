package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;

/** Le joueur essaie de casser la boîte aux lettres d'un autre. */
@Getter
public final class MailboxNotOwnedException extends MailException {
    private final PlayerId player;
    private final Mailbox mailbox;

    public MailboxNotOwnedException(PlayerId player, Mailbox mailbox) {
        super("La boîte aux lettres de " + mailbox.owner().value() + " n'appartient pas au joueur " + player.value());
        this.player = player;
        this.mailbox = mailbox;
    }
}
