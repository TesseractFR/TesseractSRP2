package onl.tesseract.srp.mail.domain.model.attachment;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant d'un objet joint à une lettre. Il distingue deux piles identiques dans la même lettre. */
public record MailAttachmentId(@NonNull UUID value) {

    /** @return un nouvel identifiant, différent de tous les autres */
    public static MailAttachmentId generate() {
        return new MailAttachmentId(UUID.randomUUID());
    }
}
