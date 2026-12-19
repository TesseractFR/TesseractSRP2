package onl.tesseract.srp.player.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;

/** L'objet n'est plus dans la boîte aux lettres. */
@Getter
public class MailboxItemNotFoundException extends RuntimeException {
    private final MailboxItemId itemId;

    public MailboxItemNotFoundException(MailboxItemId itemId) {
        super("L'objet " + itemId.value() + " n'est plus dans la boîte aux lettres");
        this.itemId = itemId;
    }
}
