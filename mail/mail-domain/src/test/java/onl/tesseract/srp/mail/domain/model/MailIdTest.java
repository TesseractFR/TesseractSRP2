package onl.tesseract.srp.mail.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MailIdTest {

    @Test
    void generate_returnsADifferentIdEachTime() {
        // when
        MailId first = MailId.generate();
        MailId second = MailId.generate();

        // then
        assertNotEquals(first, second);
    }

    @Test
    void constructor_throwsWhenValueIsNull() {
        assertThrows(NullPointerException.class, () -> new MailId(null));
    }
}
