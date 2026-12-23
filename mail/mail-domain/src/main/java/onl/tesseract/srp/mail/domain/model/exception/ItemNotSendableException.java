package onl.tesseract.srp.mail.domain.model.exception;

/** Le joueur essaie de joindre un objet interdit dans le courrier. */
public final class ItemNotSendableException extends MailException {

    public ItemNotSendableException() {
        super("Cet objet ne peut pas être envoyé par courrier");
    }
}
