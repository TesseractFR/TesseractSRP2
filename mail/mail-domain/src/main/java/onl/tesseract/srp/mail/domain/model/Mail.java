package onl.tesseract.srp.mail.domain.model;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachmentId;
import onl.tesseract.srp.mail.domain.model.exception.MailAttachmentNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Lettre qui attend son destinataire, connecté ou non, jusqu'à ce qu'il la supprime. */
@Getter
public class Mail {
    /** Nombre maximal d'objets joints, pour qu'ils tiennent sur une ligne du menu de lecture. */
    public static final int MAX_ATTACHMENTS = 9;

    private final MailId id;
    private final PlayerId recipient;
    private final MailSender sender;
    private final MailSubject subject;
    private final MailBody body;
    private final Instant sentAt;
    private final List<MailAttachment> attachments;
    private MailStatus status;

    /** Reconstruit une lettre existante, par exemple à la lecture en base. */
    public Mail(@NonNull MailId id, @NonNull PlayerId recipient, @NonNull MailSender sender, @NonNull MailSubject subject,
                @NonNull MailBody body, @NonNull Instant sentAt, @NonNull MailStatus status,
                @NonNull List<MailAttachment> attachments) {
        this.id = id;
        this.recipient = recipient;
        this.sender = sender;
        this.subject = subject;
        this.body = body;
        this.sentAt = sentAt;
        this.status = status;
        this.attachments = new ArrayList<>(attachments);
    }

    /** @return une nouvelle lettre sans objet, pas encore lue, avec un nouvel identifiant */
    public static Mail create(@NonNull PlayerId recipient, @NonNull MailSender sender, @NonNull MailSubject subject,
                              @NonNull MailBody body, @NonNull Instant sentAt) {
        return create(recipient, sender, subject, body, sentAt, List.of());
    }

    /**
     * @return une nouvelle lettre qui porte ces objets, pas encore lue, avec un nouvel identifiant
     * @throws TooManyAttachmentsException s'il y a plus de {@link #MAX_ATTACHMENTS} objets
     */
    public static Mail create(@NonNull PlayerId recipient, @NonNull MailSender sender, @NonNull MailSubject subject,
                              @NonNull MailBody body, @NonNull Instant sentAt, @NonNull List<ItemSnapshot> items) {
        if (items.size() > MAX_ATTACHMENTS) {
            throw new TooManyAttachmentsException(items.size());
        }
        return new Mail(MailId.generate(), recipient, sender, subject, body, sentAt, MailStatus.UNREAD,
                items.stream().map(MailAttachment::create).toList());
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

    /** @throws MailNotOwnedException si la lettre est adressée à un autre joueur */
    public void checkAddressedTo(@NonNull PlayerId player) {
        if (!isAddressedTo(player)) {
            throw new MailNotOwnedException(player, id);
        }
    }

    /** @return les objets que le destinataire n'a pas encore récupérés, liste vide si aucun */
    public List<MailAttachment> getAttachments() {
        return List.copyOf(attachments);
    }

    /** @return {@code true} s'il reste des objets à récupérer */
    public boolean hasUnclaimedAttachments() {
        return !attachments.isEmpty();
    }

    /** @throws MailAttachmentNotFoundException si l'objet a déjà été récupéré */
    public MailAttachment getAttachment(@NonNull MailAttachmentId attachmentId) {
        return attachments.stream()
                .filter(attachment -> attachment.id().equals(attachmentId))
                .findFirst()
                .orElseThrow(() -> new MailAttachmentNotFoundException(id, attachmentId));
    }

    /**
     * Retire un objet de la lettre, quand le destinataire le récupère.
     *
     * @return l'objet retiré
     * @throws MailAttachmentNotFoundException si l'objet a déjà été récupéré
     */
    public ItemSnapshot removeAttachment(@NonNull MailAttachmentId attachmentId) {
        MailAttachment attachment = getAttachment(attachmentId);
        attachments.remove(attachment);
        return attachment.item();
    }

    /** Remet dans la lettre un objet que le destinataire n'a finalement pas reçu. */
    public void putBackAttachment(@NonNull MailAttachment attachment) {
        attachments.add(attachment);
    }
}
