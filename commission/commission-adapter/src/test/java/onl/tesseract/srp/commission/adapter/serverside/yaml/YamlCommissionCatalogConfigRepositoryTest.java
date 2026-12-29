package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YamlCommissionCatalogConfigRepositoryTest {

    private static final File DELIVERED_CONFIG = new File("../../plugin/src/main/resources/Tesseract/commission/commissions.yml");

    private YamlConfiguration yaml;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        yaml = new YamlConfiguration();
        yaml.loadFromString("""
                rarity-weights:
                  COMMON: 100
                quantity-by-rarity:
                  RARE:
                    quantity: 60
                    variance: 50
                harvest-tiers:
                  TITANE: 2
                """);
    }

    @Test
    void read_acceptsTheConfigurationDeliveredWithThePlugin() {
        // given
        YamlConfiguration deliveredYaml = YamlConfiguration.loadConfiguration(DELIVERED_CONFIG);

        // when / then
        assertDoesNotThrow(() -> YamlCommissionCatalogConfigRepository.read(deliveredYaml));
    }

    @Test
    void read_readsTheConfiguredValues() {
        // when
        CommissionCatalogConfig catalogConfig = YamlCommissionCatalogConfigRepository.read(yaml);

        // then
        assertEquals(Map.of(new MaterialName("TITANE"), 2), catalogConfig.harvestTiers());
        assertEquals(100, catalogConfig.getRarityWeight(Rarity.COMMON));
        assertEquals(new CommissionRarityQuantity(60, 50), catalogConfig.getRarityQuantity(Rarity.RARE));
    }

    @Test
    void read_usesDefaultValuesForAMissingRarity() {
        // when
        CommissionCatalogConfig catalogConfig = YamlCommissionCatalogConfigRepository.read(yaml);

        // then
        assertEquals(0, catalogConfig.getRarityWeight(Rarity.EPIC));
        assertEquals(CommissionRarityQuantity.DEFAULT, catalogConfig.getRarityQuantity(Rarity.EPIC));
    }

    @Test
    void read_asksForNoItemWhenTheFileIsMissing() {
        // when
        CommissionCatalogConfig catalogConfig = YamlCommissionCatalogConfigRepository.read(new YamlConfiguration());

        // then
        assertEquals(Map.of(), catalogConfig.harvestTiers());
        assertEquals(0, catalogConfig.getRarityWeight(Rarity.COMMON));
    }

    @Test
    void read_refusesARarityWithoutQuantity() {
        // given
        yaml.set("quantity-by-rarity.RARE.quantity", null);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionCatalogConfigRepository.read(yaml));
    }

    @Test
    void read_refusesAnUnknownRarity() {
        // given
        yaml.set("rarity-weights.COMON", 1.0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionCatalogConfigRepository.read(yaml));
    }

    @Test
    void read_refusesAHarvestTierBelowOne() {
        // given
        yaml.set("harvest-tiers.TITANE", 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionCatalogConfigRepository.read(yaml));
    }
}
