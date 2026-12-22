package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailboxMapperTest {

    private final MailboxMapper mailboxMapper = new MailboxMapper();

    @Test
    void toDomain_restoresTheMailboxWrittenByToEntity() {
        // given
        Mailbox mailbox = new Mailbox(new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001")),
                new MailboxLocation(new WorldName("elysea"), 10, 64, -20));

        // when / then
        assertEquals(mailbox, mailboxMapper.toDomain(mailboxMapper.toEntity(mailbox)));
    }
}
