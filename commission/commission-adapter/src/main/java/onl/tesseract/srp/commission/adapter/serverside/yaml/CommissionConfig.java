package onl.tesseract.srp.commission.adapter.serverside.yaml;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionQualityWeights;
import onl.tesseract.srp.commission.domain.model.commission.QuantityRate;
import onl.tesseract.srp.common.domain.model.enums.Quality;

import java.util.Map;

/**
 * Réglages des commissions.
 *
 * @param spawnRewardRate       part de la valeur des items payée au spawn, strictement positive
 * @param guildXpPerLys         XP de guilde accordée par lys de récompense
 * @param defaultUsageTaxRate   taxe d'usage d'un tableau de guilde neuf
 * @param spawnSlotsPerType     nombre de commissions par type au spawn, entre 1 et {@link CommissionBoardLevels#MAX_SLOTS}
 * @param qualityWeights        poids de tirage de la qualité minimale
 * @param quantityRateByQuality coefficient de quantité par qualité minimale
 * @param moneyBonusRates       taux du bonus d'argent par niveau d'amélioration
 */
public record CommissionConfig(double spawnRewardRate, double guildXpPerLys, UsageTaxRate defaultUsageTaxRate,
                               int spawnSlotsPerType, CommissionQualityWeights qualityWeights,
                               Map<Quality, QuantityRate> quantityRateByQuality, Map<Integer, Double> moneyBonusRates) {

    public CommissionConfig {
        if (spawnRewardRate <= 0) {
            throw new IllegalArgumentException("La part payée au spawn doit être strictement positive : " + spawnRewardRate);
        }
        if (spawnSlotsPerType < 1 || spawnSlotsPerType > CommissionBoardLevels.MAX_SLOTS) {
            throw new IllegalArgumentException("Le spawn a entre 1 et " + CommissionBoardLevels.MAX_SLOTS
                    + " commissions par type : " + spawnSlotsPerType);
        }
        quantityRateByQuality = Map.copyOf(quantityRateByQuality);
        moneyBonusRates = Map.copyOf(moneyBonusRates);
    }

    /** @return coefficient de cette qualité, neutre si elle n'est pas configurée */
    public QuantityRate getQuantityRate(Quality minimalQuality) {
        return quantityRateByQuality.getOrDefault(minimalQuality, QuantityRate.NEUTRAL);
    }

    /** @return taux du bonus d'argent à ce niveau, zéro s'il n'est pas configuré */
    public double getMoneyBonusRate(int moneyBonusLevel) {
        return moneyBonusRates.getOrDefault(moneyBonusLevel, 0.0);
    }
}
