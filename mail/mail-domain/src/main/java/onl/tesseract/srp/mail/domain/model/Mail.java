package onl.tesseract.srp.mail.domain.model;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;

import java.time.Instant;

/** Lettre qui attend son destinataire, connecté ou non, jusqu'à ce qu'il la supprime. */
@Getter
public class Mail {
    private final MailId id;
    private final PlayerId recipient;
    private final MailSender sender;
    private final MailSubject subject;
    private final MailBody body;
    private final Instant sentAt;
    private MailStatus status;

    /** Reconstruit une lettre existante, par exemple à la lecture en base. */
    public Mail(@NonNull MailId id, @NonNull PlayerId recipient, @NonNull MailSender sender, @NonNull MailSubject subject,
                @NonNull MailBody body, @NonNull Instant sentAt, @NonNull MailStatus status) {
        this.id = id;
        this.recipient = recipient;
        this.sender = sender;
        this.subject = subject;
        this.body = body;
        this.sentAt = sentAt;
        this.status = status;
    }

    /** @return une nouvelle lettre, pas encore lue, avec un nouvel identifiant */
    public static Mail create(@NonNull PlayerId recipient, @NonNull MailSender sender, @NonNull MailSubject subject,
                              @NonNull MailBody body, @NonNull Instant sentAt) {
        return new Mail(MailId.generate(), recipient, sender, subject, body, sentAt, MailStatus.UNREAD);
    }

    /** Marque la lettre lue. Sans effet si elle l'est déjà. */
    public void markRead() {
        status = MailStatus.READ;
    }

    /** @return {@code true} si le destinataire ne l'a pas encore ouverte */
    public boolean isUnread() {
        return status == MailStatus.UNREAD;
    }

    /** @return {@code true} si la lettre est adressée à ce joueur */
    public boolean isAddressedTo(@NonNull PlayerId player) {
        return recipient.equals(player);
    }
}
