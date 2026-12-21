package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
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
}
