package onl.tesseract.srp.job.domain.model.talent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TalentBonusValueTest {

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentBonusValue(-0.01));
    }

    @Test
    void constructor_acceptsZero() {
        // when / then
        assertEquals(0.0, new TalentBonusValue(0).value());
    }

    @Test
    void add_sumsBothValues() {
        // when
        TalentBonusValue sum = new TalentBonusValue(0.10).add(new TalentBonusValue(0.05));

        // then
        assertEquals(0.15, sum.value(), 1e-9);
    }

    @Test
    void toMultiplier_isOnePlusValue() {
        // when / then
        assertEquals(1.15, new TalentBonusValue(0.15).toMultiplier(), 1e-9);
    }
}
