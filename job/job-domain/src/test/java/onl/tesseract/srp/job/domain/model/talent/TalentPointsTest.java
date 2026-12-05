package onl.tesseract.srp.job.domain.model.talent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TalentPointsTest {

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentPoints(-1));
    }

    @Test
    void one_isOnePoint() {
        // when / then
        assertEquals(1, TalentPoints.ONE.value());
    }

    @Test
    void add_sumsPoints() {
        // when
        TalentPoints sum = new TalentPoints(2).add(new TalentPoints(3));

        // then
        assertEquals(new TalentPoints(5), sum);
    }

    @Test
    void subtract_returnsDifference() {
        // when
        TalentPoints difference = new TalentPoints(5).subtract(new TalentPoints(3));

        // then
        assertEquals(new TalentPoints(2), difference);
    }

    @Test
    void subtract_throwsWhenResultWouldBeNegative() {
        // given
        TalentPoints points = new TalentPoints(2);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> points.subtract(new TalentPoints(3)));
    }

    @Test
    void isAtLeast_comparesPoints() {
        // given
        TalentPoints points = new TalentPoints(3);

        // when / then
        assertTrue(points.isAtLeast(new TalentPoints(2)));
        assertTrue(points.isAtLeast(new TalentPoints(3)));
        assertFalse(points.isAtLeast(new TalentPoints(4)));
    }
}
