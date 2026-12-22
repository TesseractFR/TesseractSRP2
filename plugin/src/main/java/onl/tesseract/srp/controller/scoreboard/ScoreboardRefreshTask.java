package onl.tesseract.srp.controller.scoreboard;

import onl.tesseract.srp.common.domain.port.serverside.TaskSchedulerPort;
import org.bukkit.Bukkit;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Met à jour chaque seconde le scoreboard des joueurs connectés. */
@Component
public class ScoreboardRefreshTask {

    private static final long PERIOD_TICKS = 20L;

    private final TaskSchedulerPort taskSchedulerPort;
    private final ScoreboardDisplay scoreboardDisplay;

    public ScoreboardRefreshTask(TaskSchedulerPort taskSchedulerPort, ScoreboardDisplay scoreboardDisplay) {
        this.taskSchedulerPort = taskSchedulerPort;
        this.scoreboardDisplay = scoreboardDisplay;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        taskSchedulerPort.runTimer(PERIOD_TICKS, PERIOD_TICKS,
                () -> Bukkit.getOnlinePlayers().forEach(scoreboardDisplay::refresh));
    }
}
