package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MailboxAccessServiceTest {

    private static final PlayerId OWNER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final MailboxLocation LOCATION = new MailboxLocation(new WorldName("elysea"), 10, 64, 10);
    private static final Mailbox MAILBOX = new Mailbox(OWNER, LOCATION);

    private CampementPort campementPort;
    private MailboxAccessService mailboxAccessService;

    @BeforeEach
    void setUp() {
        MailboxRepository mailboxRepository = mock(MailboxRepository.class);
        campementPort = mock(CampementPort.class);
        mailboxAccessService = new MailboxAccessService(mailboxRepository, campementPort);
        when(mailboxRepository.findById(OWNER)).thenReturn(Optional.of(MAILBOX));
        when(mailboxRepository.findMailboxByLocation(LOCATION)).thenReturn(Optional.of(MAILBOX));
    }

    @Test
    void findMailboxByLocation_returnsTheMailboxInTheCampementOfItsOwner() {
        // given
        when(campementPort.isInOwnCampement(OWNER, LOCATION.chunkCoord())).thenReturn(true);

        // when / then
        assertEquals(Optional.of(MAILBOX), mailboxAccessService.findMailboxByLocation(LOCATION));
    }

    @Test
    void findMailboxByLocation_ignoresAMailboxThatLeftTheCampementOfItsOwner() {
        // given
        when(campementPort.isInOwnCampement(OWNER, LOCATION.chunkCoord())).thenReturn(false);

        // when / then
        assertEquals(Optional.empty(), mailboxAccessService.findMailboxByLocation(LOCATION));
    }

    @Test
    void findMailboxByOwner_returnsTheMailboxInTheCampementOfThePlayer() {
        // given
        when(campementPort.isInOwnCampement(OWNER, LOCATION.chunkCoord())).thenReturn(true);

        // when / then
        assertEquals(Optional.of(MAILBOX), mailboxAccessService.findMailboxByOwner(OWNER));
    }

    @Test
    void findMailboxByOwner_ignoresAMailboxThatLeftTheCampementOfItsOwner() {
        // given
        when(campementPort.isInOwnCampement(OWNER, LOCATION.chunkCoord())).thenReturn(false);

        // when / then
        assertEquals(Optional.empty(), mailboxAccessService.findMailboxByOwner(OWNER));
    }
}
