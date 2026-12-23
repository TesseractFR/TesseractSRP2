package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;

import java.time.Instant;
import java.util.List;

/**
 * Port de persistance des lettres. {@link #getById} lève {@link MailNotFoundException}
 * si la lettre n'existe pas ou a été supprimée.
 */
public interface MailRepository extends Repository<Mail, MailId> {
    /** @return les lettres adressées au joueur, de la plus récente à la plus ancienne, liste vide si aucune */
    List<Mail> findMailsByRecipient(PlayerId recipient);

    /** @return les identifiants des lettres envoyées strictement avant cet instant, liste vide si aucune */
    List<MailId> findMailIdsSentBefore(Instant instant);
}
