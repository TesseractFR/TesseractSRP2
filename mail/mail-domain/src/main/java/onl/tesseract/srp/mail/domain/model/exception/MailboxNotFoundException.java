package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Le joueur n'a pas posé de boîte aux lettres. */
@Getter
public final class MailboxNotFoundException extends MailException {
    private final PlayerId owner;

    public MailboxNotFoundException(PlayerId owner) {
        super("Le joueur " + owner.value() + " n'a pas de boîte aux lettres");
        this.owner = owner;
    }
}
