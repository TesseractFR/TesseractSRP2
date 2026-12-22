package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.exception.MailboxAlreadyPlacedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxOutsideCampementException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;

/** Pose et retire la boîte aux lettres d'un joueur : une seule, dans son propre campement. */
public class MailboxPlacementService {
    private final MailboxRepository mailboxRepository;
    private final MailboxAccessService mailboxAccessService;
    private final CampementPort campementPort;

    public MailboxPlacementService(@NonNull MailboxRepository mailboxRepository,
                                   @NonNull MailboxAccessService mailboxAccessService, @NonNull CampementPort campementPort) {
        this.mailboxRepository = mailboxRepository;
        this.mailboxAccessService = mailboxAccessService;
        this.campementPort = campementPort;
    }

    /**
     * Vérifie que le joueur peut poser sa boîte sur ce bloc, sans rien enregistrer.
     *
     * @throws MailboxOutsideCampementException si le bloc n'est pas dans le campement du joueur
     * @throws MailboxAlreadyPlacedException    si le joueur a déjà une boîte en service
     */
    public void checkPlacement(@NonNull PlayerId player, @NonNull MailboxLocation location) {
        if (!campementPort.isInOwnCampement(player, location.chunkCoord())) {
            throw new MailboxOutsideCampementException(player, location);
        }
        mailboxAccessService.findMailboxByOwner(player).ifPresent(existingMailbox -> {
            throw new MailboxAlreadyPlacedException(existingMailbox);
        });
    }

    /**
     * Enregistre la boîte que le joueur vient de poser, avec les mêmes refus que {@link #checkPlacement}.
     * Elle remplace la boîte hors service qui occupait encore ce bloc, ou celle que le joueur avait ailleurs.
     */
    public void place(@NonNull PlayerId player, @NonNull MailboxLocation location) {
        checkPlacement(player, location);
        mailboxRepository.findMailboxByLocation(location)
                .ifPresent(abandonedMailbox -> mailboxRepository.deleteById(abandonedMailbox.owner()));
        mailboxRepository.save(new Mailbox(player, location));
    }

    /**
     * Retire la boîte que le joueur casse. Une boîte hors service peut être retirée par n'importe qui : son propriétaire
     * n'a plus accès à cet endroit. Ne fait rien si aucune boîte n'est enregistrée sur ce bloc.
     *
     * @throws MailboxNotOwnedException si la boîte est en service et appartient à un autre joueur
     */
    public void remove(@NonNull PlayerId player, @NonNull MailboxLocation location) {
        mailboxAccessService.findMailboxByLocation(location)
                .filter(mailbox -> !mailbox.isOwnedBy(player))
                .ifPresent(mailbox -> {
                    throw new MailboxNotOwnedException(player, mailbox);
                });
        mailboxRepository.findMailboxByLocation(location)
                .ifPresent(mailbox -> mailboxRepository.deleteById(mailbox.owner()));
    }
}
