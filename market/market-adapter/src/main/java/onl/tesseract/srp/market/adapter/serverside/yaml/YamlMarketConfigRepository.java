package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.AuctionTaxBracket;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRank;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Charge une fois, à la création du bean, la configuration du marché depuis {@code market.yml} dans un
 * {@link MarketConfig}. Le plugin copie ce fichier au démarrage avant de créer les beans : il est toujours
 * présent. Une clé absente, un grade ou un rang inconnu, ou une valeur invalide empêche le démarrage ; une
 * modification demande un redémarrage.
 */
@Component
public class YamlMarketConfigRepository implements AuctionConfigRepository, MarketLimitConfig {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/market/market.yml");

    private final MarketConfig marketConfig;

    public YamlMarketConfigRepository() {
        this.marketConfig = load(YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile()));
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
    public int getScrollMaxPricePercent() {
        return marketConfig.scrollMaxPricePercent();
    }

    @Override
    public int getMaxShops(PlayerRank grade) {
        return marketConfig.maxShopsByGrade().getOrDefault(grade, 0);
    }

    @Override
    public int getMaxShops(GuildRank guildRank) {
        return marketConfig.maxShopsByGuildRank().getOrDefault(guildRank, 0);
    }

    @Override
    public int getMaxListings(PlayerRank grade) {
        return marketConfig.maxListingsByGrade().getOrDefault(grade, 0);
    }

    private static MarketConfig load(ConfigurationSection yaml) {
        return new MarketConfig(
                readLimits(yaml, "shops.max-by-grade", PlayerRank.class),
                readLimits(yaml, "shops.max-by-guild-rank", GuildRank.class),
                Duration.ofHours(requireKey(yaml, "auction.listing-duration-hours").getLong("auction.listing-duration-hours")),
                readLimits(yaml, "auction.max-listings-by-grade", PlayerRank.class),
                readTax(yaml),
                requireKey(yaml, "auction.scroll-max-price-percent").getInt("auction.scroll-max-price-percent"));
    }

    /** Les tranches sont une liste : {@code - { from: 1000, rate: 10 }}, de la moins chère à la plus chère. */
    private static AuctionTax readTax(ConfigurationSection yaml) {
        List<AuctionTaxBracket> brackets = requireKey(yaml, "auction.tax-brackets").getMapList("auction.tax-brackets").stream()
                .map(bracket -> new AuctionTaxBracket(MoneyValue.of(readBracketValue(bracket, "from")), readBracketValue(bracket, "rate")))
                .toList();
        return new AuctionTax(brackets);
    }

    private static int readBracketValue(Map<?, ?> bracket, String key) {
        if (!(bracket.get(key) instanceof Number value)) {
            throw new IllegalArgumentException("Une tranche de auction.tax-brackets n'a pas de nombre « " + key + " » : " + bracket);
        }
        return value.intValue();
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

    private static ConfigurationSection requireKey(ConfigurationSection yaml, String key) {
        if (!yaml.contains(key)) {
            throw new IllegalArgumentException("La clé " + key + " manque dans market.yml");
        }
        return yaml;
    }
}
