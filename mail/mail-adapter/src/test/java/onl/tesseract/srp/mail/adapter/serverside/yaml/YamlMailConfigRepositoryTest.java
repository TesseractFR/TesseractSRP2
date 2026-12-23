package onl.tesseract.srp.mail.adapter.serverside.yaml;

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
        assertEquals(Duration.ofDays(90), mailConfig.mailLifetime());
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
