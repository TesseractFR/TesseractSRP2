package onl.tesseract.srp.mail.domain.model.attachment;

import lombok.NonNull;

/** Objet joint à une lettre, qui attend que le destinataire le récupère. */
public record MailAttachment(@NonNull MailAttachmentId id, @NonNull ItemSnapshot item) {

    /** @return un nouvel objet joint, avec un nouvel identifiant */
    public static MailAttachment create(@NonNull ItemSnapshot item) {
        return new MailAttachment(MailAttachmentId.generate(), item);
    }
}
