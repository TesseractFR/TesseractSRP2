package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotFoundException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;

import java.util.Optional;

/**
 * Port de persistance des boîtes aux lettres posées, identifiées par leur propriétaire. {@link #getById} lève
 * {@link MailboxNotFoundException} si le joueur n'a pas posé de boîte.
 */
public interface MailboxRepository extends Repository<Mailbox, PlayerId> {
    /** @return la boîte posée sur ce bloc, ou {@link Optional#empty()} s'il n'y en a pas */
    Optional<Mailbox> findMailboxByLocation(MailboxLocation location);
}
