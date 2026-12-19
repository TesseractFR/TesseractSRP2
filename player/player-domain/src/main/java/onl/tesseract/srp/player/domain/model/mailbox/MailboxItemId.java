package onl.tesseract.srp.player.domain.model.mailbox;

/** Identifiant d'un objet de la boîte aux lettres, attribué par la base. */
public record MailboxItemId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public MailboxItemId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant d'objet de la boîte aux lettres vaut au moins 1 : " + value);
        }
    }
}
