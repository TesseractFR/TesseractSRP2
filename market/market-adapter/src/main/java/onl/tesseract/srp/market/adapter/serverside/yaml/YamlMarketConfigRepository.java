package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.auction.AuctionDeposit;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ListingLimitConfigPort;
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
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Charge une fois, à la création du bean, la configuration du marché depuis {@code market.yml} dans un
 * {@link MarketConfig}. Au premier démarrage, le plugin n'a pas encore copié ce fichier : la configuration livrée
 * avec le plugin est lue à sa place. Une section absente, un grade ou un rang inconnu, ou une valeur invalide empêche
 * le démarrage ; une modification demande un redémarrage.
 */
@Component
public class YamlMarketConfigRepository implements ShopLimitConfigPort, ListingLimitConfigPort, AuctionConfigRepository {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/market/market.yml");
    private static final String DEFAULT_CONFIG_RESOURCE = "/Tesseract/market/market.yml";

    private final MarketConfig marketConfig;

    public YamlMarketConfigRepository() {
        this(readYaml());
    }

    /** Lit une configuration déjà ouverte, pour les tests. */
    YamlMarketConfigRepository(ConfigurationSection yaml) {
        this.marketConfig = load(yaml);
    }

    @Override
    public Optional<ShopLimit> findPlayerShopLimit(PlayerGrade grade) {
        return Optional.ofNullable(marketConfig.shopLimitsByGrade().get(grade));
    }

    @Override
    public Optional<ShopLimit> findGuildShopLimit(GuildRank guildRank) {
        return Optional.ofNullable(marketConfig.shopLimitsByGuildRank().get(guildRank));
    }

    @Override
    public Optional<ListingLimit> findListingLimit(PlayerGrade grade) {
        return Optional.ofNullable(marketConfig.listingLimitsByGrade().get(grade));
    }

    @Override
    public Duration getListingDuration() {
        return marketConfig.listingDuration();
    }

    @Override
    public AuctionTax getTax() {
        return marketConfig.auctionTax();
    }

    @Override
    public AuctionDeposit getDeposit() {
        return marketConfig.auctionDeposit();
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
                readLimits(yaml, "shops.max-by-grade", PlayerRank.class, PlayerGrade::new, ShopLimit::new),
                readLimits(yaml, "shops.max-by-guild-rank",
                        onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank.class, GuildRank::new, ShopLimit::new),
                Duration.ofHours(readInt(yaml, "auction.listing-duration-hours")),
                readLimits(yaml, "auction.max-listings-by-grade", PlayerRank.class, PlayerGrade::new, ListingLimit::new),
                new AuctionDeposit(MoneyValue.of(readInt(yaml, "auction.deposit-per-stack"))),
                new AuctionTax(readInt(yaml, "auction.tax-percent")));
    }

    /**
     * @param toKey   construit la clé du marché à partir du nom du grade ou du rang
     * @param toLimit construit la limite à partir du nombre lu
     * @return les limites de la section, indexées par grade ou par rang ; un nom inconnu ou une limite négative empêche
     * le démarrage, au lieu de donner une limite de zéro sans prévenir
     */
    private static <K extends Enum<K>, R, L> Map<R, L> readLimits(ConfigurationSection yaml, String sectionName, Class<K> keyType,
                                                                  Function<String, R> toKey, IntFunction<L> toLimit) {
        ConfigurationSection section = Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .orElseThrow(() -> new IllegalArgumentException("La section " + sectionName + " manque dans market.yml"));
        Map<R, L> limits = new HashMap<>();
        for (String name : section.getKeys(false)) {
            limits.put(toKey.apply(readEnum(keyType, name, sectionName).name()), toLimit.apply(section.getInt(name)));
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

    private static int readInt(ConfigurationSection yaml, String key) {
        if (!yaml.isInt(key)) {
            throw new IllegalArgumentException("La clé " + key + " de market.yml doit être un nombre entier");
        }
        return yaml.getInt(key);
    }
}
