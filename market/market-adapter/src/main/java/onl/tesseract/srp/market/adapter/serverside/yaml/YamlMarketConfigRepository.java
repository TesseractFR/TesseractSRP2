package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Charge une fois, à la création du bean, la configuration du marché depuis {@code market.yml} dans un
 * {@link MarketConfig}. Au premier démarrage, le plugin n'a pas encore copié ce fichier : la configuration livrée
 * avec le plugin est lue à sa place. Une section absente, un grade ou un rang inconnu, ou une valeur invalide empêche
 * le démarrage ; une modification demande un redémarrage.
 */
@Component
public class YamlMarketConfigRepository implements ShopLimitConfigPort {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/market/market.yml");
    private static final String DEFAULT_CONFIG_RESOURCE = "/Tesseract/market/market.yml";

    private final MarketConfig marketConfig;

    public YamlMarketConfigRepository() {
        this.marketConfig = load(readYaml());
    }

    @Override
    public Optional<ShopLimit> findPlayerShopLimit(PlayerGrade grade) {
        return Optional.ofNullable(marketConfig.shopLimitsByGrade().get(grade));
    }

    @Override
    public Optional<ShopLimit> findGuildShopLimit(GuildRank guildRank) {
        return Optional.ofNullable(marketConfig.shopLimitsByGuildRank().get(guildRank));
    }

    private static YamlConfiguration readYaml() {
        if (Files.exists(CONFIG_FILE_PATH)) {
            return YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile());
        }
        InputStream defaultConfig = Optional.ofNullable(YamlMarketConfigRepository.class.getResourceAsStream(DEFAULT_CONFIG_RESOURCE))
                .orElseThrow(() -> new IllegalStateException("La configuration " + DEFAULT_CONFIG_RESOURCE + " manque dans le plugin"));
        try (Reader reader = new InputStreamReader(defaultConfig, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (IOException readError) {
            throw new UncheckedIOException(readError);
        }
    }

    private static MarketConfig load(ConfigurationSection yaml) {
        return new MarketConfig(
                readLimits(yaml, "shops.max-by-grade", PlayerRank.class, PlayerGrade::new),
                readLimits(yaml, "shops.max-by-guild-rank",
                        onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank.class, GuildRank::new));
    }

    /**
     * @param toKey construit la clé du marché à partir du nom du grade ou du rang
     * @return les limites de la section, indexées par grade ou par rang ; un nom inconnu ou une limite négative empêche
     * le démarrage, au lieu de donner une limite de zéro sans prévenir
     */
    private static <K extends Enum<K>, R> Map<R, ShopLimit> readLimits(ConfigurationSection yaml, String sectionName,
                                                                      Class<K> keyType, Function<String, R> toKey) {
        ConfigurationSection section = Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .orElseThrow(() -> new IllegalArgumentException("La section " + sectionName + " manque dans market.yml"));
        Map<R, ShopLimit> limits = new HashMap<>();
        for (String name : section.getKeys(false)) {
            limits.put(toKey.apply(readEnum(keyType, name, sectionName).name()), new ShopLimit(section.getInt(name)));
        }
        return limits;
    }

    private static <K extends Enum<K>> K readEnum(Class<K> keyType, String name, String sectionName) {
        try {
            return Enum.valueOf(keyType, name);
        } catch (IllegalArgumentException unknownName) {
            throw new IllegalArgumentException("« " + name + " » n'est pas un " + keyType.getSimpleName() + " connu, dans " + sectionName,
                    unknownName);
        }
    }
}
