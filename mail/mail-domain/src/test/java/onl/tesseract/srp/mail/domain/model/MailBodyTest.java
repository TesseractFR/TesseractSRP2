package onl.tesseract.srp.mail.domain.model;

import onl.tesseract.srp.mail.domain.model.exception.InvalidMailBodyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MailBodyTest {

    @Test
    void constructor_removesSurroundingSpaces() {
        // when
        MailBody body = new MailBody("\n  À demain !  \n");

        // then
        assertEquals("À demain !", body.value());
    }

    @Test
    void constructor_acceptsAnEmptyBody() {
        // when
        MailBody body = new MailBody("   ");

        // then
        assertEquals("", body.value());
    }

    @Test
    void constructor_acceptsTheMaximumLength() {
        // given
        String longestBody = "a".repeat(MailBody.MAX_LENGTH);

        // when
        MailBody body = new MailBody(longestBody);

        // then
        assertEquals(longestBody, body.value());
    }

    @Test
    void constructor_throwsWhenBodyIsTooLong() {
        // given
        String tooLongBody = "a".repeat(MailBody.MAX_LENGTH + 1);

        // when / then
        assertThrows(InvalidMailBodyException.class, () -> new MailBody(tooLongBody));
    }
}
