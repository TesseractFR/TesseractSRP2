package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JobItemTest {

    private static final Material ITEM = new Material("POUSSIERE_DE_FER");

    @ParameterizedTest
    @ValueSource(doubles = {-0.01, 1.01})
    void constructor_rejectsBaseChanceOutsideProbabilityRange(double baseChance) {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new JobItem(ITEM, baseChance, 0.0, new JobExperience(1)));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.01, 1.01})
    void constructor_rejectsBaseQualityOutsideProbabilityRange(double baseQuality) {
        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> new JobItem(ITEM, 0.0, baseQuality, new JobExperience(1)));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.5, 1.0})
    void constructor_acceptsProbabilityBounds(double chance) {
        // when
        JobItem item = new JobItem(ITEM, chance, chance, new JobExperience(2));

        // then
        assertEquals(chance, item.baseChance());
        assertEquals(chance, item.baseQuality());
        assertEquals(new JobExperience(2), item.experience());
    }
}
