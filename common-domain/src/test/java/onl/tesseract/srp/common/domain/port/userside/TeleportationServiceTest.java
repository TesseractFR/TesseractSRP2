package onl.tesseract.srp.common.domain.port.userside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.TeleportationPort;
import onl.tesseract.srp.common.domain.port.serverside.TeleportationSettingsPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeleportationServiceTest {

    private static final int DURATION = 20;
    private static final String ANIMATION_ID = "default";

    private TeleportationPort teleportationPort;
    private TeleportationService teleportationService;
    private PlayerId playerId;
    private Coordinate start;
    private Coordinate destination;

    @BeforeEach
    void setUp() {
        teleportationPort = mock(TeleportationPort.class);
        TeleportationSettingsPort settingsPort = mock(TeleportationSettingsPort.class);
        teleportationService = new TeleportationService(teleportationPort, settingsPort);
        playerId = new PlayerId(UUID.randomUUID());
        start = new Coordinate(1.5, 64, 1.5, new ChunkCoord(0, 0, "elysea"));
        destination = new Coordinate(100.5, 70, 100.5, new ChunkCoord(6, 6, "elysea"));
        when(teleportationPort.getLocation(playerId)).thenReturn(start);
        when(teleportationPort.isOnline(playerId)).thenReturn(true);
        when(teleportationPort.runTimer(anyLong(), anyLong(), any())).thenReturn(mock(TeleportationPort.Cancellable.class));
    }

    @Test
    void teleport_rejectsNullCallback() {
        // given
        Runnable callback = null;

        // when / then
        assertThrows(NullPointerException.class,
                () -> teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID, callback));
    }

    @Test
    void teleport_withoutCallback_teleportsWhenDelayElapses() {
        // given
        teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID);
        ArgumentCaptor<Runnable> timerTask = ArgumentCaptor.forClass(Runnable.class);
        verify(teleportationPort).runTimer(anyLong(), anyLong(), timerTask.capture());

        // when
        timerTask.getValue().run();
        verify(teleportationPort, never()).teleport(playerId, destination);
        timerTask.getValue().run();

        // then
        verify(teleportationPort).teleport(playerId, destination);
    }

    @Test
    void teleport_runsCallbackAfterTeleportation() {
        // given
        AtomicBoolean callbackRan = new AtomicBoolean();
        Runnable callback = () -> callbackRan.set(true);
        teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID, callback);
        ArgumentCaptor<Runnable> timerTask = ArgumentCaptor.forClass(Runnable.class);
        verify(teleportationPort).runTimer(anyLong(), anyLong(), timerTask.capture());

        // when
        timerTask.getValue().run();
        timerTask.getValue().run();

        // then
        verify(teleportationPort).teleport(playerId, destination);
        assertTrue(callbackRan.get());
    }
}
