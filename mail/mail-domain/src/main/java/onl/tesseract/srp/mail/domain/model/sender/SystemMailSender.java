package onl.tesseract.srp.mail.domain.model.sender;

import lombok.NonNull;

/** Lettre envoyée par le serveur, et non par un joueur. */
public record SystemMailSender(@NonNull SystemMailSource source) implements MailSender {
}
