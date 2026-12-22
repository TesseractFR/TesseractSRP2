package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;

/** Le joueur essaie de poser sa boîte aux lettres hors de son propre campement. */
@Getter
public final class MailboxOutsideCampementException extends MailException {
    private final PlayerId player;
    private final MailboxLocation location;

    public MailboxOutsideCampementException(PlayerId player, MailboxLocation location) {
        super("Le bloc " + location + " n'est pas dans le campement du joueur " + player.value());
        this.player = player;
        this.location = location;
    }
}
