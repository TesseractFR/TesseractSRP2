package onl.tesseract.srp.teleportation.domain.port.userside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.PlayerLocationPort;
import onl.tesseract.srp.common.domain.port.serverside.TaskSchedulerPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationEffectsPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationSettingsPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TeleportationServiceTest {

    private static final int DURATION = 20;
    private static final String ANIMATION_ID = "default";

    private TeleportationPort teleportationPort;
    private PlayerLocationPort playerLocationPort;
    private TeleportationEffectsPort effectsPort;
    private TaskSchedulerPort taskSchedulerPort;
    private TaskSchedulerPort.Cancellable scheduledTask;
    private TeleportationService teleportationService;
    private PlayerId playerId;
    private Coordinate start;
    private Coordinate destination;

    @BeforeEach
    void setUp() {
        teleportationPort = mock(TeleportationPort.class);
        playerLocationPort = mock(PlayerLocationPort.class);
        effectsPort = mock(TeleportationEffectsPort.class);
        taskSchedulerPort = mock(TaskSchedulerPort.class);
        scheduledTask = mock(TaskSchedulerPort.Cancellable.class);
        TeleportationSettingsPort settingsPort = mock(TeleportationSettingsPort.class);
        teleportationService = new TeleportationService(teleportationPort, playerLocationPort, effectsPort,
                taskSchedulerPort, settingsPort);
        playerId = new PlayerId(UUID.randomUUID());
        start = new Coordinate(1.5, 64, 1.5, new ChunkCoord(0, 0, "elysea"));
        destination = new Coordinate(100.5, 70, 100.5, new ChunkCoord(6, 6, "elysea"));
        when(playerLocationPort.findLocation(playerId)).thenReturn(Optional.of(start));
        when(playerLocationPort.isOnline(playerId)).thenReturn(true);
        when(taskSchedulerPort.runTimer(anyLong(), anyLong(), any())).thenReturn(scheduledTask);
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
        Runnable timerTask = captureTimerTask();

        // when
        timerTask.run();
        verify(teleportationPort, never()).teleport(playerId, destination);
        timerTask.run();

        // then
        verify(teleportationPort).teleport(playerId, destination);
    }

    @Test
    void teleport_runsCallbackAfterTeleportation() {
        // given
        AtomicBoolean callbackRan = new AtomicBoolean();
        Runnable callback = () -> callbackRan.set(true);
        teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID, callback);
        Runnable timerTask = captureTimerTask();

        // when
        timerTask.run();
        timerTask.run();

        // then
        verify(teleportationPort).teleport(playerId, destination);
        assertTrue(callbackRan.get());
    }

    @Test
    void teleport_doesNothingWhenPlayerIsOffline() {
        // given
        when(playerLocationPort.findLocation(playerId)).thenReturn(Optional.empty());

        // when
        teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID);

        // then
        verifyNoInteractions(effectsPort, taskSchedulerPort, teleportationPort);
    }

    @Test
    void teleport_cancelsWhenPlayerMoves() {
        // given
        teleportationService.teleport(playerId, destination, DURATION, ANIMATION_ID);
        Runnable timerTask = captureTimerTask();
        Coordinate moved = new Coordinate(5.5, 64, 1.5, new ChunkCoord(0, 0, "elysea"));
        when(playerLocationPort.findLocation(playerId)).thenReturn(Optional.of(moved));

        // when
        timerTask.run();

        // then
        verify(scheduledTask).cancel();
        verify(effectsPort).removeBlindness(playerId);
        verify(effectsPort).sendCancelledMessage(playerId);
        verify(teleportationPort, never()).teleport(any(), any());
    }

    private Runnable captureTimerTask() {
        ArgumentCaptor<Runnable> timerTask = ArgumentCaptor.forClass(Runnable.class);
        verify(taskSchedulerPort).runTimer(anyLong(), anyLong(), timerTask.capture());
        return timerTask.getValue();
    }
}
