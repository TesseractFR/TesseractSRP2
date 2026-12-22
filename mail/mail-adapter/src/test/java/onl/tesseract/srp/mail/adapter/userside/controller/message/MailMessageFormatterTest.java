package onl.tesseract.srp.mail.adapter.userside.controller.message;

import onl.tesseract.srp.mail.domain.model.MailBody;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailMessageFormatterTest {

    private final MailMessageFormatter mailMessageFormatter = new MailMessageFormatter();

    @Test
    void formatBody_keepsAnOrdinaryText() {
        // given
        MailBody body = new MailBody("Rendez-vous demain\nau campement");

        // when / then
        assertEquals("Rendez-vous demain\nau campement", mailMessageFormatter.formatBody(body));
    }

    @Test
    void formatBody_splitsAWordWiderThanALine() {
        // given
        MailBody body = new MailBody("a".repeat(80));

        // when / then
        assertEquals("a".repeat(35) + " " + "a".repeat(35) + " " + "a".repeat(10), mailMessageFormatter.formatBody(body));
    }
}
