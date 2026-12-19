package onl.tesseract.srp.player.domain.model.mailbox;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MailboxItemIdTest {

    @Test
    void constructor_throwsWhenTheValueIsLessThanOne() {
        assertThrows(IllegalArgumentException.class, () -> new MailboxItemId(0));
    }
}
