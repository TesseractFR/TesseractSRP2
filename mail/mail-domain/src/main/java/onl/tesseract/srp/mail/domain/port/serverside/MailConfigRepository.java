package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.time.Duration;

/** Port d'accès aux paramètres de configuration du courrier. */
public interface MailConfigRepository {
    /** @return durée pendant laquelle une lettre est gardée après son envoi */
    Duration getMailLifetime();

    /** @return frais de port, en lys, de chaque pile d'objets jointe à la lettre d'un joueur ; zéro si l'envoi est gratuit */
    MoneyValue getPostagePerAttachment();
}
