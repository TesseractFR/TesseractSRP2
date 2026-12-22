package onl.tesseract.srp.mail.domain.model.exception;

import onl.tesseract.srp.common.domain.model.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailboxNotFoundExceptionTest {

    @Test
    void getMessage_namesThePlayerWithoutMailbox() {
        // given
        PlayerId owner = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));

        // when
        MailboxNotFoundException exception = new MailboxNotFoundException(owner);

        // then
        assertEquals(owner, exception.getOwner());
        assertEquals("Le joueur 00000000-0000-0000-0000-000000000001 n'a pas de boîte aux lettres", exception.getMessage());
    }
}
