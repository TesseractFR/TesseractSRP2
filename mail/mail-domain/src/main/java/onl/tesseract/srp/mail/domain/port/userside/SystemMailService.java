package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

import java.time.Clock;

/**
 * Envoie une lettre au nom du serveur. Les autres modules passent par ici pour écrire à un joueur, connecté ou non,
 * qu'il ait posé sa boîte aux lettres ou non.
 */
public class SystemMailService {
    private final MailRepository mailRepository;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public SystemMailService(@NonNull MailRepository mailRepository, @NonNull EventPublisher eventPublisher, @NonNull Clock clock) {
        this.mailRepository = mailRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    /**
     * Envoie une lettre du serveur, qui arrive non lue, puis publie un {@link MailReceivedEvent}.
     *
     * @return la lettre envoyée
     */
    public Mail send(@NonNull PlayerId recipient, @NonNull SystemMailSource source, @NonNull MailSubject subject, @NonNull MailBody body) {
        Mail mail = mailRepository.save(Mail.create(recipient, new SystemMailSender(source), subject, body, clock.instant()));
        eventPublisher.publish(new MailReceivedEvent(mail));
        return mail;
    }
}
