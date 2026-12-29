package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionQualityWeights;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionConfigRepository;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Lit les réglages des commissions dans {@code commissions.yml}, une fois au démarrage. Valeur absente : valeur par
 * défaut. Une valeur invalide empêche le démarrage.
 */
@Component
public class YamlCommissionConfigRepository implements CommissionConfigRepository {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/commission/commissions.yml");

    private final CommissionConfig commissionConfig;

    public YamlCommissionConfigRepository() {
        this.commissionConfig = read(YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile()));
    }

    @Override
    public double getSpawnRewardRate() {
        return commissionConfig.spawnRewardRate();
    }

    @Override
    public double getMoneyBonusRate(int moneyBonusLevel) {
        return commissionConfig.getMoneyBonusRate(moneyBonusLevel);
    }

    @Override
    public double getGuildXpPerLys() {
        return commissionConfig.guildXpPerLys();
    }

    @Override
    public UsageTaxRate getDefaultUsageTaxRate() {
        return commissionConfig.defaultUsageTaxRate();
    }

    @Override
    public CommissionQualityWeights getQualityWeights() {
        return commissionConfig.qualityWeights();
    }

    @Override
    public QuantityRate getQuantityRate(Quality minimalQuality) {
        return commissionConfig.getQuantityRate(minimalQuality);
    }

    @Override
    public int getSpawnSlotsPerType() {
        return commissionConfig.spawnSlotsPerType();
    }

    static CommissionConfig read(ConfigurationSection yaml) {
        return new CommissionConfig(
                yaml.getDouble("spawn-reward-rate", 0.5),
                yaml.getDouble("guild-xp-per-lys", 0.1),
                new UsageTaxRate(yaml.getInt("default-usage-tax-percent", 25)),
                yaml.getInt("spawn-slots-per-type", 6),
                loadQualityWeights(yaml),
                loadQuantityRates(yaml),
                loadMoneyBonusRates(yaml));
    }

    private static CommissionQualityWeights loadQualityWeights(ConfigurationSection yaml) {
        Map<Quality, Double> weights = new EnumMap<>(Quality.class);
        for (String quality : findKeys(yaml, "quality-weights")) {
            weights.put(Quality.valueOf(quality), yaml.getDouble("quality-weights." + quality));
        }
        if (weights.isEmpty()) {
            weights.put(Quality.NORMAL, 1.0);
        }
        return new CommissionQualityWeights(weights);
    }

    private static Map<Quality, QuantityRate> loadQuantityRates(ConfigurationSection yaml) {
        Map<Quality, QuantityRate> rates = new EnumMap<>(Quality.class);
        for (String quality : findKeys(yaml, "quantity-rate-by-quality")) {
            rates.put(Quality.valueOf(quality), new QuantityRate(yaml.getDouble("quantity-rate-by-quality." + quality)));
        }
        return rates;
    }

    private static Map<Integer, Double> loadMoneyBonusRates(ConfigurationSection yaml) {
        Map<Integer, Double> rates = new HashMap<>();
        for (String level : findKeys(yaml, "money-bonus-rates")) {
            rates.put(Integer.parseInt(level), yaml.getDouble("money-bonus-rates." + level));
        }
        return rates;
    }

    private static Set<String> findKeys(ConfigurationSection yaml, String sectionName) {
        return Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .map(section -> section.getKeys(false))
                .orElse(Set.of());
    }
}
