package onl.tesseract.srp.mail.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Duration;

/**
 * Charge une fois, à la création du bean, la configuration du courrier depuis le fichier YAML du serveur dans un
 * {@link MailConfig}. Une modification du fichier demande un redémarrage.
 */
@Component
public class YamlMailConfigRepository implements MailConfigRepository {
    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/mail/mail.yml");

    private final MailConfig mailConfig;

    public YamlMailConfigRepository() {
        this.mailConfig = read(YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile()));
    }

    @Override
    public Duration getMailLifetime() {
        return mailConfig.mailLifetime();
    }

    @Override
    public MoneyValue getPostagePerAttachment() {
        return mailConfig.postagePerAttachment();
    }

    /**
     * Fichier ou valeur absente : valeur par défaut. Une valeur invalide empêche le démarrage, car une durée mal lue
     * détruirait des lettres.
     */
    static MailConfig read(ConfigurationSection yaml) {
        return new MailConfig(Duration.ofDays(readWholeNumber(yaml, "lifetime-days", (int) MailConfig.DEFAULT_MAIL_LIFETIME.toDays())),
                MoneyValue.of(readWholeNumber(yaml, "postage-per-attachment", MailConfig.DEFAULT_POSTAGE_PER_ATTACHMENT)));
    }

    private static int readWholeNumber(ConfigurationSection yaml, String key, int defaultValue) {
        if (yaml.contains(key) && !yaml.isInt(key)) {
            throw new IllegalArgumentException(key + " doit être un nombre entier dans mail.yml : " + yaml.get(key));
        }
        return yaml.getInt(key, defaultValue);
    }
}
