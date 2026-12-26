package onl.tesseract.srp.market.adapter.serverside.yaml;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.auction.AuctionDeposit;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YamlMarketConfigRepositoryTest {

    private static final File DELIVERED_CONFIG = new File("../../plugin/src/main/resources/Tesseract/market/market.yml");

    private YamlConfiguration yaml;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        yaml = new YamlConfiguration();
        yaml.loadFromString("""
                shops:
                  max-by-grade: { Explorateur: 1 }
                  max-by-guild-rank: { HAMEAU: 2 }
                auction:
                  listing-duration-hours: 72
                  max-listings-by-grade: { Explorateur: 3 }
                  deposit-per-stack: 10
                  tax-percent: 5
                """);
    }

    @Test
    void load_acceptsTheConfigurationDeliveredWithThePlugin() {
        // given
        YamlConfiguration deliveredConfig = YamlConfiguration.loadConfiguration(DELIVERED_CONFIG);

        // when / then
        assertDoesNotThrow(() -> YamlMarketConfigRepository.load(deliveredConfig));
    }

    @Test
    void load_readsTheAuctionValues() {
        // when
        MarketConfig marketConfig = YamlMarketConfigRepository.load(yaml);

        // then
        assertEquals(Duration.ofDays(3), marketConfig.listingDuration());
        assertEquals(new AuctionDeposit(MoneyValue.of(10)), marketConfig.auctionDeposit());
        assertEquals(new AuctionTax(5), marketConfig.auctionTax());
        assertEquals(Map.of(new PlayerGrade("Explorateur"), new ListingLimit(3)), marketConfig.listingLimitsByGrade());
    }

    @ParameterizedTest
    @ValueSource(strings = {"listing-duration-hours", "max-listings-by-grade", "deposit-per-stack", "tax-percent"})
    void load_refusesAMissingAuctionValue(String key) {
        // given
        yaml.set("auction." + key, null);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> YamlMarketConfigRepository.load(yaml));
    }
}
