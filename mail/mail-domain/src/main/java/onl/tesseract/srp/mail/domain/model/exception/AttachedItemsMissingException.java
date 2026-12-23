package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** L'expéditeur n'a plus dans son inventaire les objets qu'il a choisi de joindre. */
@Getter
public final class AttachedItemsMissingException extends MailException {
    private final PlayerId sender;

    public AttachedItemsMissingException(PlayerId sender) {
        super("Le joueur " + sender.value() + " n'a plus les objets à joindre dans son inventaire");
        this.sender = sender;
    }
}
