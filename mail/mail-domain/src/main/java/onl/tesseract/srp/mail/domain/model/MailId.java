package onl.tesseract.srp.mail.domain.model;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant d'une lettre. Il est tiré au hasard à l'envoi, pour que le domaine crée la lettre complète sans attendre la base. */
public record MailId(@NonNull UUID value) {

    /** @return un nouvel identifiant, différent de tous les autres */
    public static MailId generate() {
        return new MailId(UUID.randomUUID());
    }
}
