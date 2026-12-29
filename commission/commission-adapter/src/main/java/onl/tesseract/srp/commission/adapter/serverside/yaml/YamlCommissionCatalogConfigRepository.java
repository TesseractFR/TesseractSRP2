package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;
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
 * Lit dans {@code commissions.yml}, une fois au démarrage, les items de récolte demandés et le tirage par rareté.
 * Fichier absent : aucun item demandé. Une valeur invalide empêche le démarrage.
 */
@Component
public class YamlCommissionCatalogConfigRepository {

    private static final Path CONFIG_FILE_PATH = Path.of("plugins/Tesseract/commission/commissions.yml");

    private final CommissionCatalogConfig commissionCatalogConfig;

    public YamlCommissionCatalogConfigRepository() {
        this.commissionCatalogConfig = read(YamlConfiguration.loadConfiguration(CONFIG_FILE_PATH.toFile()));
    }

    public CommissionCatalogConfig getCatalogConfig() {
        return commissionCatalogConfig;
    }

    static CommissionCatalogConfig read(ConfigurationSection yaml) {
        return new CommissionCatalogConfig(loadHarvestTiers(yaml), loadRarityWeights(yaml), loadRarityQuantities(yaml));
    }

    private static Map<MaterialName, Integer> loadHarvestTiers(ConfigurationSection yaml) {
        Map<MaterialName, Integer> tiers = new HashMap<>();
        for (String material : findKeys(yaml, "harvest-tiers")) {
            tiers.put(new MaterialName(material), yaml.getInt("harvest-tiers." + material));
        }
        return tiers;
    }

    private static Map<Rarity, Double> loadRarityWeights(ConfigurationSection yaml) {
        Map<Rarity, Double> weights = new EnumMap<>(Rarity.class);
        for (String rarity : findKeys(yaml, "rarity-weights")) {
            weights.put(Rarity.valueOf(rarity), yaml.getDouble("rarity-weights." + rarity));
        }
        return weights;
    }

    private static Map<Rarity, CommissionRarityQuantity> loadRarityQuantities(ConfigurationSection yaml) {
        Map<Rarity, CommissionRarityQuantity> quantities = new EnumMap<>(Rarity.class);
        for (String rarity : findKeys(yaml, "quantity-by-rarity")) {
            String path = "quantity-by-rarity." + rarity;
            quantities.put(Rarity.valueOf(rarity),
                    new CommissionRarityQuantity(yaml.getInt(path + ".quantity"), yaml.getDouble(path + ".variance")));
        }
        return quantities;
    }

    private static Set<String> findKeys(ConfigurationSection yaml, String sectionName) {
        return Optional.ofNullable(yaml.getConfigurationSection(sectionName))
                .map(section -> section.getKeys(false))
                .orElse(Set.of());
    }
}
