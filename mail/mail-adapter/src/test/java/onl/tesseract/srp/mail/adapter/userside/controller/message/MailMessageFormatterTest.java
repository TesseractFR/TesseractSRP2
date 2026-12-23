package onl.tesseract.srp.mail.adapter.userside.controller.message;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.mail.domain.model.MailBody;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailMessageFormatterTest {

    private final MailMessageFormatter mailMessageFormatter = new MailMessageFormatter();

    @Test
    void formatPostageLines_givesTheTotalAndThePriceOfAnItem() {
        // when
        List<String> lines = mailMessageFormatter.formatPostageLines(MoneyValue.of(30), MoneyValue.of(10)).stream()
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .toList();

        // then
        assertEquals(List.of("Frais de port : 30 lys (10 lys par objet joint)"), lines);
    }

    @Test
    void formatPostageLines_isEmptyWhenSendingItemsIsFree() {
        // when / then
        assertEquals(List.of(), mailMessageFormatter.formatPostageLines(MoneyValue.of(0), MoneyValue.of(0)));
    }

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
