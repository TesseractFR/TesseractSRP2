package onl.tesseract.srp.mail.domain.port.serverside;

import java.time.Duration;

/** Port d'accès aux paramètres de configuration du courrier. */
public interface MailConfigRepository {
    /** @return durée pendant laquelle une lettre est gardée après son envoi */
    Duration getMailLifetime();
}
