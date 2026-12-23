package onl.tesseract.srp.mail.adapter.serverside.yaml;

import lombok.NonNull;

import java.time.Duration;

/**
 * Configuration du courrier lue dans {@code mail.yml}.
 *
 * @param mailLifetime durée de vie d'une lettre, d'au moins un jour
 */
public record MailConfig(@NonNull Duration mailLifetime) {
    static final Duration DEFAULT_MAIL_LIFETIME = Duration.ofDays(90);

    public MailConfig {
        if (mailLifetime.compareTo(Duration.ofDays(1)) < 0) {
            throw new IllegalArgumentException("Une lettre doit être gardée au moins un jour : " + mailLifetime);
        }
    }
}
