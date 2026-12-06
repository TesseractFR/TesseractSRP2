package onl.tesseract.srp.job.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobLevelTest {

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void constructor_rejectsLevelBelowOne(int value) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new JobLevel(value));
    }

    @Test
    void first_isLevelOne() {
        // when / then
        assertEquals(1, JobLevel.FIRST.value());
    }

    @Test
    void next_returnsLevelAbove() {
        // given
        JobLevel level = new JobLevel(4);

        // when
        JobLevel next = level.next();

        // then
        assertEquals(new JobLevel(5), next);
    }

    @Test
    void isAtLeast_comparesLevels() {
        // given
        JobLevel level = new JobLevel(3);

        // when / then
        assertTrue(level.isAtLeast(new JobLevel(2)));
        assertTrue(level.isAtLeast(new JobLevel(3)));
        assertFalse(level.isAtLeast(new JobLevel(4)));
    }
}
