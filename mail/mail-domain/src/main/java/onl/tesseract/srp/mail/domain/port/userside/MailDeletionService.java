package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailHasUnclaimedAttachmentsException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

/** Supprime une lettre du courrier de son destinataire. */
public class MailDeletionService {
    private final MailRepository mailRepository;

    public MailDeletionService(@NonNull MailRepository mailRepository) {
        this.mailRepository = mailRepository;
    }

    /**
     * Supprime une lettre du joueur, lue ou non.
     *
     * @throws MailNotFoundException si la lettre n'existe plus
     * @throws MailNotOwnedException si la lettre est adressée à un autre joueur
     * @throws MailHasUnclaimedAttachmentsException s'il reste des objets à récupérer : ils seraient perdus
     */
    public void delete(@NonNull PlayerId player, @NonNull MailId mailId) {
        Mail mail = mailRepository.getById(mailId);
        mail.checkAddressedTo(player);
        if (mail.hasUnclaimedAttachments()) {
            throw new MailHasUnclaimedAttachmentsException(mailId);
        }
        mailRepository.deleteById(mailId);
    }
}
