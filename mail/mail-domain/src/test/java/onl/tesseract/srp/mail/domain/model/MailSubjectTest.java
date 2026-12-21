package onl.tesseract.srp.mail.domain.model;

import onl.tesseract.srp.mail.domain.model.exception.InvalidMailSubjectException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MailSubjectTest {

    @Test
    void constructor_removesSurroundingSpaces() {
        // when
        MailSubject subject = new MailSubject("  Bonjour  ");

        // then
        assertEquals("Bonjour", subject.value());
    }

    @Test
    void constructor_throwsWhenSubjectIsBlank() {
        // when / then
        assertThrows(InvalidMailSubjectException.class, () -> new MailSubject("   "));
    }

    @Test
    void constructor_acceptsTheMaximumLength() {
        // given
        String longestSubject = "a".repeat(MailSubject.MAX_LENGTH);

        // when
        MailSubject subject = new MailSubject(longestSubject);

        // then
        assertEquals(longestSubject, subject.value());
    }

    @Test
    void constructor_throwsWhenSubjectIsTooLong() {
        // given
        String tooLongSubject = "a".repeat(MailSubject.MAX_LENGTH + 1);

        // when / then
        assertThrows(InvalidMailSubjectException.class, () -> new MailSubject(tooLongSubject));
    }
}
