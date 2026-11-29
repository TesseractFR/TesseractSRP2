package onl.tesseract.srp.common.domain.model.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QualityTest {

    @Test
    void next_returnsFollowingQuality() {
        // given
        Quality quality = Quality.NORMAL;

        // when
        Quality next = quality.next();

        // then
        assertEquals(Quality.GOOD, next);
    }

    @Test
    void next_staysExceptionalAtMaximum() {
        // given
        Quality quality = Quality.EXCEPTIONAL;

        // when
        Quality next = quality.next();

        // then
        assertEquals(Quality.EXCEPTIONAL, next);
    }

    @Test
    void isAtLeast_isTrueForHigherOrEqualQuality() {
        // given
        Quality quality = Quality.GOOD;

        // when / then
        assertTrue(quality.isAtLeast(Quality.NORMAL));
        assertTrue(quality.isAtLeast(Quality.GOOD));
    }

    @Test
    void isAtLeast_isFalseForLowerQuality() {
        // given
        Quality quality = Quality.GOOD;

        // when
        boolean atLeastVeryGood = quality.isAtLeast(Quality.VERY_GOOD);

        // then
        assertFalse(atLeastVeryGood);
    }

    @Test
    void isAtMost_isTrueForLowerOrEqualQuality() {
        // given
        Quality quality = Quality.GOOD;

        // when / then
        assertTrue(quality.isAtMost(Quality.VERY_GOOD));
        assertTrue(quality.isAtMost(Quality.GOOD));
    }

    @Test
    void isAtMost_isFalseForHigherQuality() {
        // given
        Quality quality = Quality.GOOD;

        // when
        boolean atMostNormal = quality.isAtMost(Quality.NORMAL);

        // then
        assertFalse(atMostNormal);
    }
}
