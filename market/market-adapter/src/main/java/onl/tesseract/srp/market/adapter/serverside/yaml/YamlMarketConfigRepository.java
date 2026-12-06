package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Charge une fois, à la création du bean, la configuration du marché depuis {@code market.yml} dans un
 * {@link MarketConfig}. Le plugin copie ce fichier au démarrage avant de créer les beans : il est toujours
 * présent. Une section absente, un grade ou un rang inconnu, ou une valeur invalide empêche le démarrage ; une
 * modification demande un redémarrage.
 */
@Component
public class YamlMarketConfigRepository implements MarketLimitConfig {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/market/market.yml");

    private final MarketConfig marketConfig;

    public YamlMarketConfigRepository() {
        this.marketConfig = load(YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile()));
    }

    @Override
    public int getMaxShops(PlayerRank grade) {
        return marketConfig.maxShopsByGrade().getOrDefault(grade, 0);
    }

    @Override
    public int getMaxShops(GuildRank guildRank) {
        return marketConfig.maxShopsByGuildRank().getOrDefault(guildRank, 0);
    }

    private static MarketConfig load(ConfigurationSection yaml) {
        return new MarketConfig(
                readLimits(yaml, "shops.max-by-grade", PlayerRank.class),
                readLimits(yaml, "shops.max-by-guild-rank", GuildRank.class));
    }

    /**
     * @return les limites de la section, indexées par grade ou par rang ; un nom inconnu empêche le démarrage, au lieu
     * de donner une limite de zéro sans prévenir
     */
    private static <K extends Enum<K>> Map<K, Integer> readLimits(ConfigurationSection yaml, String sectionName, Class<K> keyType) {
        ConfigurationSection section = Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .orElseThrow(() -> new IllegalArgumentException("La section " + sectionName + " manque dans market.yml"));
        Map<K, Integer> limits = new EnumMap<>(keyType);
        for (String name : section.getKeys(false)) {
            limits.put(readEnum(keyType, name, sectionName), section.getInt(name));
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
