package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Le joueur essaie de s'écrire à lui-même. */
@Getter
public final class SelfMailException extends MailException {
    private final PlayerId player;

    public SelfMailException(PlayerId player) {
        super("Le joueur " + player.value() + " ne peut pas s'écrire à lui-même");
        this.player = player;
    }
}
