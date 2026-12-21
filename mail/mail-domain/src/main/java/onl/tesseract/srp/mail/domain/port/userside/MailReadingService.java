package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

import java.util.List;

/** Donne au joueur accès à son courrier. */
public class MailReadingService {
    private final MailRepository mailRepository;

    public MailReadingService(@NonNull MailRepository mailRepository) {
        this.mailRepository = mailRepository;
    }

    /** @return les lettres du joueur, de la plus récente à la plus ancienne, liste vide si aucune */
    public List<Mail> findMailsByRecipient(@NonNull PlayerId recipient) {
        return mailRepository.findMailsByRecipient(recipient);
    }

    /**
     * Ouvre une lettre du joueur et la marque lue.
     *
     * @return la lettre ouverte
     * @throws MailNotFoundException si la lettre n'existe plus
     * @throws MailNotOwnedException si la lettre est adressée à un autre joueur
     */
    public Mail read(@NonNull PlayerId reader, @NonNull MailId mailId) {
        Mail mail = mailRepository.getById(mailId);
        if (!mail.isAddressedTo(reader)) {
            throw new MailNotOwnedException(reader, mailId);
        }
        if (mail.isUnread()) {
            mail.markRead();
            mailRepository.save(mail);
        }
        return mail;
    }

    /** @return nombre de lettres du joueur qu'il n'a pas encore ouvertes, zéro si aucune */
    public int countUnread(@NonNull PlayerId recipient) {
        return (int) mailRepository.findMailsByRecipient(recipient).stream()
                .filter(Mail::isUnread)
                .count();
    }
}
