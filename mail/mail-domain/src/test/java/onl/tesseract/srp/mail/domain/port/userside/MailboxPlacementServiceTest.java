package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.domain.model.exception.MailboxAlreadyPlacedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxOutsideCampementException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailboxPlacementServiceTest {

    private static final PlayerId OWNER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId OTHER_PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final MailboxLocation LOCATION = new MailboxLocation(new WorldName("elysea"), 10, 64, 10);
    private static final MailboxLocation OLD_LOCATION = new MailboxLocation(new WorldName("elysea"), 500, 64, 500);

    private MailboxRepository mailboxRepository;
    private CampementPort campementPort;
    private MailboxPlacementService mailboxPlacementService;

    @BeforeEach
    void setUp() {
        mailboxRepository = mock(MailboxRepository.class);
        campementPort = mock(CampementPort.class);
        mailboxPlacementService = new MailboxPlacementService(mailboxRepository,
                new MailboxAccessService(mailboxRepository, campementPort), campementPort);
        when(campementPort.isInOwnCampement(OWNER, LOCATION.chunkCoord())).thenReturn(true);
    }

    @Test
    void place_savesTheMailboxInTheCampementOfThePlayer() {
        // when
        mailboxPlacementService.place(OWNER, LOCATION);

        // then
        verify(mailboxRepository).save(new Mailbox(OWNER, LOCATION));
    }

    @Test
    void place_throwsOutsideTheCampementOfThePlayer() {
        // when / then
        MailboxOutsideCampementException refusal = assertThrows(MailboxOutsideCampementException.class,
                () -> mailboxPlacementService.place(OWNER, OLD_LOCATION));
        assertEquals(OWNER, refusal.getPlayer());
        assertEquals(OLD_LOCATION, refusal.getLocation());
        verify(mailboxRepository, never()).save(any());
    }

    @Test
    void place_throwsWhenThePlayerAlreadyHasAMailbox() {
        // given
        when(mailboxRepository.findById(OWNER)).thenReturn(Optional.of(new Mailbox(OWNER, OLD_LOCATION)));
        when(campementPort.isInOwnCampement(OWNER, OLD_LOCATION.chunkCoord())).thenReturn(true);

        // when / then
        MailboxAlreadyPlacedException refusal = assertThrows(MailboxAlreadyPlacedException.class,
                () -> mailboxPlacementService.place(OWNER, LOCATION));
        assertEquals(new Mailbox(OWNER, OLD_LOCATION), refusal.getExistingMailbox());
        verify(mailboxRepository, never()).save(any());
    }

    @Test
    void place_replacesAMailboxThatLeftTheCampementOfThePlayer() {
        // given
        when(mailboxRepository.findById(OWNER)).thenReturn(Optional.of(new Mailbox(OWNER, OLD_LOCATION)));

        // when
        mailboxPlacementService.place(OWNER, LOCATION);

        // then
        verify(mailboxRepository).save(new Mailbox(OWNER, LOCATION));
    }

    @Test
    void place_deletesTheAbandonedMailboxOfAnotherPlayerOnTheSameBlock() {
        // given
        when(mailboxRepository.findMailboxByLocation(LOCATION)).thenReturn(Optional.of(new Mailbox(OTHER_PLAYER, LOCATION)));

        // when
        mailboxPlacementService.place(OWNER, LOCATION);

        // then
        verify(mailboxRepository).deleteById(OTHER_PLAYER);
        verify(mailboxRepository).save(new Mailbox(OWNER, LOCATION));
    }

    @Test
    void remove_deletesTheMailboxOfThePlayer() {
        // given
        when(mailboxRepository.findMailboxByLocation(LOCATION)).thenReturn(Optional.of(new Mailbox(OWNER, LOCATION)));

        // when
        mailboxPlacementService.remove(OWNER, LOCATION);

        // then
        verify(mailboxRepository).deleteById(OWNER);
    }

    @Test
    void remove_throwsWhenTheMailboxBelongsToAnotherPlayer() {
        // given
        when(mailboxRepository.findMailboxByLocation(LOCATION)).thenReturn(Optional.of(new Mailbox(OWNER, LOCATION)));

        // when / then
        MailboxNotOwnedException refusal = assertThrows(MailboxNotOwnedException.class,
                () -> mailboxPlacementService.remove(OTHER_PLAYER, LOCATION));
        assertEquals(OTHER_PLAYER, refusal.getPlayer());
        assertEquals(new Mailbox(OWNER, LOCATION), refusal.getMailbox());
        verify(mailboxRepository, never()).deleteById(any());
    }

    @Test
    void remove_doesNothingWhenNoMailboxIsRegisteredOnTheBlock() {
        // when
        mailboxPlacementService.remove(OWNER, LOCATION);

        // then
        verify(mailboxRepository, never()).deleteById(any());
    }

    @Test
    void remove_letsAnyoneDeleteAMailboxThatLeftTheCampementOfItsOwner() {
        // given
        when(mailboxRepository.findMailboxByLocation(OLD_LOCATION)).thenReturn(Optional.of(new Mailbox(OWNER, OLD_LOCATION)));

        // when
        mailboxPlacementService.remove(OTHER_PLAYER, OLD_LOCATION);

        // then
        verify(mailboxRepository).deleteById(OWNER);
    }
}
