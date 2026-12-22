package onl.tesseract.srp.mail.domain.model.mailbox;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Boîte aux lettres posée par un joueur. Elle n'est qu'un point d'accès à son courrier : elle ne contient aucune lettre.
 * Un joueur n'en a qu'une, donc elle est identifiée par son propriétaire.
 */
public record Mailbox(@NonNull PlayerId owner, @NonNull MailboxLocation location) {

    /** @return {@code true} si la boîte est celle de ce joueur */
    public boolean isOwnedBy(@NonNull PlayerId player) {
        return owner.equals(player);
    }
}
