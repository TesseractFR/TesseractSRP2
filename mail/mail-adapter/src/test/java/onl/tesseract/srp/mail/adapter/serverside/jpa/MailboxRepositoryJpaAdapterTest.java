package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailboxEntity;
import onl.tesseract.srp.mail.adapter.serverside.jpa.repository.MailboxJpaRepository;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotFoundException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MailboxRepositoryJpaAdapterTest {

    private static final PlayerId OWNER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final MailboxLocation LOCATION = new MailboxLocation(new WorldName("elysea"), 10, 64, -10);
    private static final MailboxLocation NEW_LOCATION = new MailboxLocation(new WorldName("elysea"), 12, 64, -10);

    private MailboxJpaRepository mailboxJpaRepository;
    private MailboxRepositoryJpaAdapter mailboxRepositoryJpaAdapter;

    @BeforeEach
    void setUp() {
        mailboxJpaRepository = mock(MailboxJpaRepository.class);
        mailboxRepositoryJpaAdapter = new MailboxRepositoryJpaAdapter(mailboxJpaRepository);
    }

    @Test
    void findMailboxByLocation_readsTheMailboxOfTheBlock() {
        // given
        MailboxEntity entity = new MailboxEntity();
        entity.setOwnerUuid(OWNER.value());
        entity.setWorld("elysea");
        entity.setX(10);
        entity.setY(64);
        entity.setZ(-10);
        when(mailboxJpaRepository.findByWorldAndXAndYAndZ("elysea", 10, 64, -10)).thenReturn(Optional.of(entity));

        // when / then
        assertEquals(Optional.of(new Mailbox(OWNER, LOCATION)), mailboxRepositoryJpaAdapter.findMailboxByLocation(LOCATION));
    }

    @Test
    void findMailboxByLocation_followsAMailboxThatMoved() {
        // given
        mailboxRepositoryJpaAdapter.save(new Mailbox(OWNER, LOCATION));

        // when
        mailboxRepositoryJpaAdapter.save(new Mailbox(OWNER, NEW_LOCATION));

        // then
        assertEquals(Optional.empty(), mailboxRepositoryJpaAdapter.findMailboxByLocation(LOCATION));
        assertEquals(Optional.of(new Mailbox(OWNER, NEW_LOCATION)),
                mailboxRepositoryJpaAdapter.findMailboxByLocation(NEW_LOCATION));
    }

    @Test
    void getById_throwsWhenThePlayerHasNoMailbox() {
        // when / then
        assertThrows(MailboxNotFoundException.class, () -> mailboxRepositoryJpaAdapter.getById(OWNER));
    }
}
