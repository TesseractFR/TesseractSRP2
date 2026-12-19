package onl.tesseract.srp.player.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import onl.tesseract.srp.player.domain.port.serverside.MailboxItemRepository;

/** Dépose des objets dans la boîte aux lettres des joueurs. */
public class MailboxDepositService {
    private final MailboxItemRepository mailboxItemRepository;

    public MailboxDepositService(@NonNull MailboxItemRepository mailboxItemRepository) {
        this.mailboxItemRepository = mailboxItemRepository;
    }

    /** Dépose une pile dans la boîte du joueur, même s'il est hors ligne. La boîte n'a pas de limite. */
    public void deposit(PlayerId owner, SerializedItem item) {
        mailboxItemRepository.create(owner, item);
    }
}
