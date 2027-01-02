package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YamlCommissionConfigRepositoryTest {

    private static final File DELIVERED_CONFIG = new File("../../plugin/src/main/resources/Tesseract/commission/commissions.yml");

    private YamlConfiguration yaml;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        yaml = new YamlConfiguration();
        yaml.loadFromString("""
                spawn-reward-rate: 0.4
                guild-xp-per-lys: 0.2
                spawn-slots-per-type: 4
                default-usage-tax-percent: 30
                quality-weights:
                  NORMAL: 35
                quantity-rate-by-quality:
                  GOOD: 0.6
                money-bonus-rates:
                  1: 0.02
                """);
    }

    @Test
    void read_acceptsTheConfigurationDeliveredWithThePlugin() {
        // given
        YamlConfiguration deliveredYaml = YamlConfiguration.loadConfiguration(DELIVERED_CONFIG);

        // when / then
        assertDoesNotThrow(() -> YamlCommissionConfigRepository.read(deliveredYaml));
    }

    @Test
    void read_readsTheConfiguredValues() {
        // when
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.read(yaml);

        // then
        assertEquals(0.4, commissionConfig.spawnRewardRate());
        assertEquals(0.2, commissionConfig.guildXpPerLys());
        assertEquals(4, commissionConfig.spawnSlotsPerType());
        assertEquals(new UsageTaxRate(30), commissionConfig.defaultUsageTaxRate());
        assertEquals(35, commissionConfig.qualityWeights().getWeightOf(Quality.NORMAL));
        assertEquals(new QuantityRate(0.6), commissionConfig.getQuantityRate(Quality.GOOD));
        assertEquals(0.02, commissionConfig.getMoneyBonusRate(1));
    }

    @Test
    void read_usesNeutralValuesForMissingEntries() {
        // when
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.read(yaml);

        // then
        assertEquals(QuantityRate.NEUTRAL, commissionConfig.getQuantityRate(Quality.POOR));
        assertEquals(0, commissionConfig.getMoneyBonusRate(0));
    }

    @Test
    void read_usesTheDefaultValuesWhenTheFileIsMissing() {
        // when
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.read(new YamlConfiguration());

        // then
        assertEquals(0.5, commissionConfig.spawnRewardRate());
        assertEquals(0.1, commissionConfig.guildXpPerLys());
        assertEquals(6, commissionConfig.spawnSlotsPerType());
        assertEquals(new UsageTaxRate(25), commissionConfig.defaultUsageTaxRate());
        assertEquals(1, commissionConfig.qualityWeights().getWeightOf(Quality.NORMAL));
    }

    @Test
    void read_refusesARewardRateOfZero() {
        // given
        yaml.set("spawn-reward-rate", 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.read(yaml));
    }

    @Test
    void read_refusesNoSpawnSlot() {
        // given
        yaml.set("spawn-slots-per-type", 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.read(yaml));
    }

    @Test
    void read_refusesAnUnknownQuality() {
        // given
        yaml.set("quantity-rate-by-quality.GREAT", 1.0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.read(yaml));
    }
}
