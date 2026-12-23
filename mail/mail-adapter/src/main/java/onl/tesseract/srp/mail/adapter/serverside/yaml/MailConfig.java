package onl.tesseract.srp.mail.adapter.serverside.yaml;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.time.Duration;

/**
 * Configuration du courrier lue dans {@code mail.yml}.
 *
 * @param mailLifetime         durée de vie d'une lettre, d'au moins un jour
 * @param postagePerAttachment frais de port de chaque pile jointe
 */
public record MailConfig(@NonNull Duration mailLifetime, @NonNull MoneyValue postagePerAttachment) {
    static final Duration DEFAULT_MAIL_LIFETIME = Duration.ofDays(90);
    static final int DEFAULT_POSTAGE_PER_ATTACHMENT = 10;

    public MailConfig {
        if (mailLifetime.compareTo(Duration.ofDays(1)) < 0) {
            throw new IllegalArgumentException("Une lettre doit être gardée au moins un jour : " + mailLifetime);
        }
    }
}
