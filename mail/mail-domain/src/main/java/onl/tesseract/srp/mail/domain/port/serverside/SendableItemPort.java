package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;

/** Port qui dit quels objets un joueur peut envoyer par courrier. */
public interface SendableItemPort {

    /**
     * Sont interdits les parchemins de contrat, qui expirent pendant que la lettre attend, et les contenants remplis
     * (boîte de Shulker, sac), qui contourneraient le nombre maximum d'objets par lettre.
     */
    boolean isSendable(ItemSnapshot item);
}
