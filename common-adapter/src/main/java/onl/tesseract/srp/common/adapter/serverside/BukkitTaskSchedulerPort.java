package onl.tesseract.srp.common.adapter.serverside;

import onl.tesseract.lib.task.TaskScheduler;
import onl.tesseract.srp.common.domain.port.serverside.TaskSchedulerPort;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.stereotype.Component;

/** Planifie les tâches répétées avec le {@link TaskScheduler} de la lib Tesseract. */
@Component
public class BukkitTaskSchedulerPort implements TaskSchedulerPort {

    private final TaskScheduler taskScheduler;

    public BukkitTaskSchedulerPort(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    @Override
    public Cancellable runTimer(long initialDelayTicks, long periodTicks, Runnable task) {
        BukkitTask bukkitTask = taskScheduler.runTimer(initialDelayTicks, periodTicks, task);
        return bukkitTask::cancel;
    }
}
