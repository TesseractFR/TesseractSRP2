package onl.tesseract.srp.mail.domain.model.sender;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Lettre écrite par un joueur. */
public record PlayerMailSender(@NonNull PlayerId player) implements MailSender {
}
