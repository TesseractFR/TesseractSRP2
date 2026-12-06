package onl.tesseract.srp.job.domain.model.talent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TalentLevelTest {

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentLevel(-1));
    }

    @Test
    void next_raisesLevelByOne() {
        // when / then
        assertEquals(new TalentLevel(1), TalentLevel.ZERO.next());
    }

    @Test
    void isUnlocked_returnsFalseAtZero() {
        // when / then
        assertFalse(TalentLevel.ZERO.isUnlocked());
        assertTrue(new TalentLevel(1).isUnlocked());
    }

    @Test
    void isGreaterThan_comparesStrictly() {
        // given
        TalentLevel max = new TalentLevel(3);

        // when / then
        assertTrue(new TalentLevel(4).isGreaterThan(max));
        assertFalse(new TalentLevel(3).isGreaterThan(max));
    }
}
