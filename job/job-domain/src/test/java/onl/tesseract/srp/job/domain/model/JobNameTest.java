package onl.tesseract.srp.job.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JobNameTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_rejectsBlankValue(String value) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new JobName(value));
    }

    @Test
    void constructor_keepsValidValue() {
        // when
        JobName jobName = new JobName("mineur");

        // then
        assertEquals("mineur", jobName.value());
    }
}
