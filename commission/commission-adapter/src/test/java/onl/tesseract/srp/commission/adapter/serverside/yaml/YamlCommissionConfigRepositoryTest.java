package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryRequirement;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeStep;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.Rarity;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
                spawn-reward-rate: 0.5
                guild-xp-per-lys: 0.1
                spawn-slots-per-type: 6
                default-usage-tax-percent: 25
                rarity-weights: { COMMON: 100 }
                quantity-by-rarity:
                  RARE: { quantity: 60, variance: 50 }
                quality-weights: { NORMAL: 35 }
                quantity-rate-by-quality: { GOOD: 0.6 }
                harvest-tiers: { TITANE: 2 }
                upgrades:
                  board-tier:
                    2: { cost: 10000, deliveries: { HARVEST: { quality: GOOD, count: 200 } } }
                  harvest-slots:
                    3: { cost: 20000, board-tier: 2 }
                  money-bonus:
                    1: { value: 0.02, cost: 5000 }
                """);
    }

    @Test
    void load_acceptsTheConfigurationDeliveredWithThePlugin() {
        // given
        YamlConfiguration deliveredConfig = YamlConfiguration.loadConfiguration(DELIVERED_CONFIG);

        // when / then
        assertDoesNotThrow(() -> YamlCommissionConfigRepository.load(deliveredConfig));
    }

    @Test
    void load_readsTheConfiguredValues() {
        // when
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.load(yaml);

        // then
        assertEquals(0.5, commissionConfig.spawnRewardRate());
        assertEquals(0.1, commissionConfig.guildXpPerLys());
        assertEquals(6, commissionConfig.spawnSlotsPerType());
        assertEquals(new UsageTaxRate(25), commissionConfig.defaultUsageTaxRate());
        assertEquals(35, commissionConfig.qualityWeights().getWeightOf(Quality.NORMAL));
        assertEquals(new QuantityRate(0.6), commissionConfig.getQuantityRate(Quality.GOOD));
        assertEquals(0.02, commissionConfig.getMoneyBonusRate(1));
        assertEquals(100, commissionConfig.getRarityWeight(Rarity.COMMON));
        assertEquals(new CommissionRarityQuantity(60, 50), commissionConfig.getRarityQuantity(Rarity.RARE));
        assertEquals(Map.of(new MaterialName("TITANE"), 2), commissionConfig.harvestTiers());
    }

    @Test
    void load_usesNeutralValuesForMissingEntries() {
        // when
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.load(yaml);

        // then
        assertEquals(QuantityRate.NEUTRAL, commissionConfig.getQuantityRate(Quality.POOR));
        assertEquals(0, commissionConfig.getMoneyBonusRate(0));
        assertEquals(0, commissionConfig.getRarityWeight(Rarity.EPIC));
        assertEquals(CommissionRarityQuantity.DEFAULT, commissionConfig.getRarityQuantity(Rarity.EPIC));
    }

    @Test
    void findUpgradeStep_returnsTheCostAndConditionsOfTheLevel() {
        // given
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.load(yaml);
        CommissionBoardDeliveryRequirement harvestDeliveries =
                new CommissionBoardDeliveryRequirement(CommissionType.HARVEST, Quality.GOOD, new ItemQuantity(200));

        // when / then
        assertEquals(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(10_000), 1, List.of(harvestDeliveries))),
                commissionConfig.findUpgradeStep(CommissionBoardUpgradeType.BOARD_TIER, 2));
        assertEquals(Optional.of(new CommissionBoardUpgradeStep(MoneyValue.of(20_000), 2, List.of())),
                commissionConfig.findUpgradeStep(CommissionBoardUpgradeType.HARVEST_SLOTS, 3));
    }

    @ParameterizedTest
    @EnumSource(CommissionBoardUpgradeType.class)
    void findUpgradeStep_findsEveryUpgradeOfTheDeliveredConfiguration(CommissionBoardUpgradeType upgradeType) {
        // given
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.load(YamlConfiguration.loadConfiguration(DELIVERED_CONFIG));
        int firstLevelToReach = upgradeType == CommissionBoardUpgradeType.MONEY_BONUS ? 1 : 2;

        // when / then
        assertDoesNotThrow(() -> commissionConfig.findUpgradeStep(upgradeType, firstLevelToReach).orElseThrow());
    }

    @Test
    void findUpgradeStep_returnsEmptyBeyondTheMaximumLevel() {
        // given
        CommissionConfig commissionConfig = YamlCommissionConfigRepository.load(yaml);

        // when / then
        assertEquals(Optional.empty(), commissionConfig.findUpgradeStep(CommissionBoardUpgradeType.BOARD_TIER, 3));
        assertEquals(Optional.empty(), commissionConfig.findUpgradeStep(CommissionBoardUpgradeType.CRAFT_SLOTS, 2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"spawn-reward-rate", "spawn-slots-per-type", "default-usage-tax-percent", "quality-weights",
            "quantity-by-rarity.RARE.quantity", "upgrades.board-tier.2.cost", "upgrades.board-tier.2.deliveries.HARVEST.quality",
            "upgrades.money-bonus.1.value"})
    void load_refusesAMissingRequiredKey(String key) {
        // given
        yaml.set(key, null);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.load(yaml));
    }

    @ParameterizedTest
    @ValueSource(strings = {"rarity-weights.COMON", "quantity-rate-by-quality.GREAT"})
    void load_refusesAnUnknownRarityOrQuality(String key) {
        // given
        yaml.set(key, 1.0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.load(yaml));
    }

    @Test
    void load_refusesMoreSlotsThanTheMenuShows() {
        // given
        yaml.set("upgrades.craft-slots.7.cost", 1000);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.load(yaml));
    }

    @Test
    void load_refusesAHarvestTierBelowOne() {
        // given
        yaml.set("harvest-tiers.TITANE", 0);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlCommissionConfigRepository.load(yaml));
    }
}
