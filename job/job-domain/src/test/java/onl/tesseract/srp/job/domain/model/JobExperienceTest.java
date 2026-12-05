package onl.tesseract.srp.job.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobExperienceTest {

    @Test
    void constructor_rejectsNegativeValue() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new JobExperience(-1));
    }

    @Test
    void none_isZero() {
        // when / then
        assertEquals(0, JobExperience.NONE.value());
    }

    @Test
    void add_sumsValues() {
        // when
        JobExperience sum = new JobExperience(30).add(new JobExperience(12));

        // then
        assertEquals(new JobExperience(42), sum);
    }

    @Test
    void subtract_returnsDifference() {
        // when
        JobExperience difference = new JobExperience(30).subtract(new JobExperience(12));

        // then
        assertEquals(new JobExperience(18), difference);
    }

    @Test
    void subtract_throwsWhenResultWouldBeNegative() {
        // given
        JobExperience experience = new JobExperience(5);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> experience.subtract(new JobExperience(6)));
    }

    @Test
    void multiply_returnsProduct() {
        // when
        JobExperience product = new JobExperience(100).multiply(3);

        // then
        assertEquals(new JobExperience(300), product);
    }

    @Test
    void isAtLeast_comparesValues() {
        // given
        JobExperience experience = new JobExperience(100);

        // when / then
        assertTrue(experience.isAtLeast(new JobExperience(99)));
        assertTrue(experience.isAtLeast(new JobExperience(100)));
        assertFalse(experience.isAtLeast(new JobExperience(101)));
    }
}
