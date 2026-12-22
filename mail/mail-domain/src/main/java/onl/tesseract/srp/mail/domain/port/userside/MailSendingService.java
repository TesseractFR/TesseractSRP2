package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.exception.SelfMailException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

import java.time.Clock;

/** Envoie une lettre d'un joueur à un autre. Le destinataire n'a pas besoin d'être connecté : la lettre l'attend. */
public class MailSendingService {
    private final MailRepository mailRepository;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public MailSendingService(@NonNull MailRepository mailRepository, @NonNull EventPublisher eventPublisher, @NonNull Clock clock) {
        this.mailRepository = mailRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    /**
     * Envoie une lettre, qui arrive non lue, puis publie un {@link MailReceivedEvent}.
     *
     * @return la lettre envoyée
     * @throws SelfMailException si l'expéditeur est aussi le destinataire
     */
    public Mail send(@NonNull PlayerId sender, @NonNull PlayerId recipient, @NonNull MailSubject subject, @NonNull MailBody body) {
        if (sender.equals(recipient)) {
            throw new SelfMailException(sender);
        }
        Mail mail = mailRepository.save(Mail.create(recipient, new PlayerMailSender(sender), subject, body, clock.instant()));
        eventPublisher.publish(new MailReceivedEvent(mail));
        return mail;
    }
}
