package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;

import java.util.Optional;

/**
 * Trouve les boîtes aux lettres en service. Une boîte n'est plus en service quand son bloc a quitté le campement de son
 * propriétaire (campement supprimé, chunk abandonné) : sinon le joueur ne pourrait plus en poser une autre.
 */
public class MailboxAccessService {
    private final MailboxRepository mailboxRepository;
    private final CampementPort campementPort;

    public MailboxAccessService(@NonNull MailboxRepository mailboxRepository, @NonNull CampementPort campementPort) {
        this.mailboxRepository = mailboxRepository;
        this.campementPort = campementPort;
    }

    /** @return la boîte en service sur ce bloc, ou {@link Optional#empty()} s'il n'y en a pas */
    public Optional<Mailbox> findMailboxByLocation(@NonNull MailboxLocation location) {
        return mailboxRepository.findMailboxByLocation(location).filter(this::isInService);
    }

    /** @return la boîte en service du joueur, ou {@link Optional#empty()} s'il n'en a pas */
    public Optional<Mailbox> findMailboxByOwner(@NonNull PlayerId owner) {
        return mailboxRepository.findById(owner).filter(this::isInService);
    }

    private boolean isInService(Mailbox mailbox) {
        return campementPort.isInOwnCampement(mailbox.owner(), mailbox.location().chunkCoord());
    }
}
