package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

import java.time.Clock;

/** Envoie une lettre d'un joueur à un autre. Le destinataire n'a pas besoin d'être connecté : la lettre l'attend. */
public class MailSendingService {
    private final MailRepository mailRepository;
    private final Clock clock;

    public MailSendingService(@NonNull MailRepository mailRepository, @NonNull Clock clock) {
        this.mailRepository = mailRepository;
        this.clock = clock;
    }

    /**
     * Envoie une lettre, qui arrive non lue.
     *
     * @return la lettre envoyée
     */
    public Mail send(@NonNull PlayerId sender, @NonNull PlayerId recipient, @NonNull MailSubject subject, @NonNull MailBody body) {
        Mail mail = Mail.create(recipient, new PlayerMailSender(sender), subject, body, clock.instant());
        return mailRepository.save(mail);
    }
}
