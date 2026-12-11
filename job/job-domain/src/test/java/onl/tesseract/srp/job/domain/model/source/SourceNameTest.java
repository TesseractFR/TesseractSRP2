package onl.tesseract.srp.job.domain.model.source;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SourceNameTest {

    @Test
    void constructor_throwsForNullName() {
        assertThrows(NullPointerException.class, () -> new SourceName(null));
    }

    @Test
    void constructor_throwsForBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new SourceName("  "));
    }
}
