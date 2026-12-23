package onl.tesseract.srp.mail.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YamlMailConfigRepositoryTest {

    private static YamlConfiguration yamlWith(String key, Object value) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set(key, value);
        return yaml;
    }

    @Test
    void read_usesTheDefaultValuesWhenTheFileIsMissing() {
        // when
        MailConfig mailConfig = YamlMailConfigRepository.read(new YamlConfiguration());

        // then
        assertEquals(new MailConfig(Duration.ofDays(90), MoneyValue.of(10)), mailConfig);
    }

    @Test
    void read_readsThePostagePerAttachment() {
        // when / then
        assertEquals(MoneyValue.of(25), YamlMailConfigRepository.read(yamlWith("postage-per-attachment", 25)).postagePerAttachment());
    }

    @Test
    void read_throwsWhenThePostageIsNegative() {
        // given
        YamlConfiguration yaml = yamlWith("postage-per-attachment", -1);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlMailConfigRepository.read(yaml));
    }

    @Test
    void read_readsTheLifetimeInDays() {
        // when / then
        assertEquals(Duration.ofDays(30), YamlMailConfigRepository.read(yamlWith("lifetime-days", 30)).mailLifetime());
    }

    @ParameterizedTest
    @ValueSource(strings = {"90j", "0.5"})
    void read_throwsWhenTheLifetimeIsNotAWholeNumber(String lifetime) {
        // given
        YamlConfiguration yaml = yamlWith("lifetime-days", lifetime);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlMailConfigRepository.read(yaml));
    }

    @Test
    void read_throwsWhenTheLifetimeIsShorterThanADay() {
        // given
        YamlConfiguration yaml = yamlWith("lifetime-days", 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlMailConfigRepository.read(yaml));
    }
}
