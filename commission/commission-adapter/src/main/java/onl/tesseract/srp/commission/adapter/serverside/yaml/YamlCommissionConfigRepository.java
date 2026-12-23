package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryRequirement;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeStep;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionQualityWeights;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionConfigRepository;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;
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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * Charge une fois, à la création du bean, la configuration des commissions depuis {@code commissions.yml}
 * dans un {@link CommissionConfig}. Au premier démarrage, le plugin n'a pas encore copié le fichier : la configuration
 * livrée avec le plugin est lue à sa place. Une valeur invalide empêche le démarrage ; une modification demande un
 * redémarrage.
 */
@Component
public class YamlCommissionConfigRepository implements CommissionConfigRepository, CommissionCatalogConfig {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/commission/commissions.yml");
    private static final String DEFAULT_CONFIG_RESOURCE = "/Tesseract/commission/commissions.yml";

    private final CommissionConfig commissionConfig;

    public YamlCommissionConfigRepository() {
        this(readYaml());
    }

    /** Lit une configuration déjà ouverte, pour les tests. */
    YamlCommissionConfigRepository(ConfigurationSection yaml) {
        this.commissionConfig = load(yaml);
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

    @Override
    public Optional<CommissionBoardUpgradeStep> findUpgradeStep(CommissionBoardUpgradeType upgradeType, int upgradeLevel) {
        return commissionConfig.findUpgradeStep(upgradeType, upgradeLevel);
    }

    @Override
    public Map<MaterialName, Integer> findAllHarvestTiers() {
        return commissionConfig.harvestTiers();
    }

    @Override
    public CommissionRarityQuantity getRarityQuantity(Rarity rarity) {
        return commissionConfig.getRarityQuantity(rarity);
    }

    @Override
    public double getRarityWeight(Rarity rarity) {
        return commissionConfig.getRarityWeight(rarity);
    }

    private static YamlConfiguration readYaml() {
        if (Files.exists(CONFIG_FILE_PATH)) {
            return YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile());
        }
        InputStream defaultConfig = Optional.ofNullable(YamlCommissionConfigRepository.class.getResourceAsStream(DEFAULT_CONFIG_RESOURCE))
                .orElseThrow(() -> new IllegalStateException("La configuration " + DEFAULT_CONFIG_RESOURCE + " manque dans le plugin"));
        try (Reader reader = new InputStreamReader(defaultConfig, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (IOException readError) {
            throw new UncheckedIOException(readError);
        }
    }

    private static CommissionConfig load(ConfigurationSection yaml) {
        Map<MaterialName, Integer> harvestTiers = new HashMap<>();
        readSection(yaml, "harvest-tiers", ConfigurationSection::getInt)
                .forEach((material, tier) -> harvestTiers.put(new MaterialName(material), tier));
        Map<Integer, Double> moneyBonusRates = new HashMap<>();
        readSection(yaml, toUpgradePath(CommissionBoardUpgradeType.MONEY_BONUS), (section, level) -> getRequiredDouble(section, level + ".value"))
                .forEach((level, rate) -> moneyBonusRates.put(Integer.parseInt(level), rate));
        return new CommissionConfig(
                yaml.getDouble("spawn-reward-rate"),
                yaml.getDouble("guild-xp-per-lys"),
                new UsageTaxRate(getRequiredInt(yaml, "default-usage-tax-percent")),
                yaml.getInt("spawn-slots-per-type"),
                readByEnum(yaml, "rarity-weights", Rarity.class, ConfigurationSection::getDouble),
                readByEnum(yaml, "quantity-by-rarity", Rarity.class, YamlCommissionConfigRepository::readRarityQuantity),
                new CommissionQualityWeights(readByEnum(yaml, "quality-weights", Quality.class, ConfigurationSection::getDouble)),
                readByEnum(yaml, "quantity-rate-by-quality", Quality.class,
                        (section, qualityName) -> new QuantityRate(section.getDouble(qualityName))),
                harvestTiers,
                readUpgradeSteps(yaml),
                moneyBonusRates);
    }

    /** @return les valeurs de la section indexées par qualité ou par rareté ; un nom inconnu empêche le démarrage */
    private static <K extends Enum<K>, T> Map<K, T> readByEnum(ConfigurationSection yaml, String sectionName, Class<K> keyType,
                                                               BiFunction<ConfigurationSection, String, T> valueReader) {
        Map<K, T> values = new EnumMap<>(keyType);
        readSection(yaml, sectionName, valueReader).forEach((name, value) -> values.put(Enum.valueOf(keyType, name), value));
        return values;
    }

    /** Lit une rareté sous la forme {@code { quantity: 300, variance: 50 }}. */
    private static CommissionRarityQuantity readRarityQuantity(ConfigurationSection section, String rarityName) {
        return new CommissionRarityQuantity(section.getInt(rarityName + ".quantity"), section.getDouble(rarityName + ".variance"));
    }

    /** Les paliers sont indexés par amélioration puis par niveau à atteindre. */
    private static Map<CommissionBoardUpgradeType, Map<Integer, CommissionBoardUpgradeStep>> readUpgradeSteps(ConfigurationSection yaml) {
        Map<CommissionBoardUpgradeType, Map<Integer, CommissionBoardUpgradeStep>> upgradeSteps =
                new EnumMap<>(CommissionBoardUpgradeType.class);
        for (CommissionBoardUpgradeType upgradeType : CommissionBoardUpgradeType.values()) {
            Map<Integer, CommissionBoardUpgradeStep> steps = new HashMap<>();
            readSection(yaml, toUpgradePath(upgradeType), YamlCommissionConfigRepository::readUpgradeStep)
                    .forEach((level, step) -> steps.put(Integer.parseInt(level), step));
            upgradeSteps.put(upgradeType, steps);
        }
        return upgradeSteps;
    }

    private static CommissionBoardUpgradeStep readUpgradeStep(ConfigurationSection upgradeSection, String level) {
        return new CommissionBoardUpgradeStep(MoneyValue.of(getRequiredInt(upgradeSection, level + ".cost")),
                upgradeSection.getInt(level + ".board-tier", 1),
                List.copyOf(readSection(upgradeSection, level + ".deliveries", YamlCommissionConfigRepository::readDeliveryRequirement).values()));
    }

    /** Lit une condition de livraison sous la forme {@code HARVEST: { quality: GOOD, count: 100 }}. */
    private static CommissionBoardDeliveryRequirement readDeliveryRequirement(ConfigurationSection deliveries, String typeName) {
        checkKeyIsSet(deliveries, typeName + ".quality");
        return new CommissionBoardDeliveryRequirement(CommissionType.valueOf(typeName),
                Quality.valueOf(deliveries.getString(typeName + ".quality")), new ItemQuantity(getRequiredInt(deliveries, typeName + ".count")));
    }

    private static int getRequiredInt(ConfigurationSection section, String key) {
        checkKeyIsSet(section, key);
        return section.getInt(key);
    }

    private static double getRequiredDouble(ConfigurationSection section, String key) {
        checkKeyIsSet(section, key);
        return section.getDouble(key);
    }

    /** Bukkit lit une clé absente comme zéro : une clé obligatoire oubliée doit au contraire empêcher le démarrage. */
    private static void checkKeyIsSet(ConfigurationSection section, String key) {
        if (!section.isSet(key)) {
            throw new IllegalArgumentException("Clé obligatoire manquante : " + section.getCurrentPath() + "." + key);
        }
    }

    /** Le nom de l'amélioration dans le fichier est celui de l'énumération : {@code BOARD_TIER} devient {@code board-tier}. */
    private static String toUpgradePath(CommissionBoardUpgradeType upgradeType) {
        return "upgrades." + upgradeType.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /** @return les valeurs de la section indexées par clé, dans l'ordre du fichier, table vide si la section est absente */
    private static <T> Map<String, T> readSection(ConfigurationSection yaml, String sectionName,
                                                  BiFunction<ConfigurationSection, String, T> valueReader) {
        Map<String, T> values = new LinkedHashMap<>();
        Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .ifPresent(section -> section.getKeys(false)
                        .forEach(key -> values.put(key, valueReader.apply(section, key))));
        return values;
    }
}
