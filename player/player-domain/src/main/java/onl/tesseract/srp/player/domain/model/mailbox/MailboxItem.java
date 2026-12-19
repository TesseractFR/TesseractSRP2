package onl.tesseract.srp.player.domain.model.mailbox;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Pile d'items qui attend son propriétaire dans sa boîte aux lettres. */
public record MailboxItem(@NonNull MailboxItemId id, @NonNull PlayerId owner, @NonNull SerializedItem item) {
}
