package onl.tesseract.srp.mail.adapter.userside.controller.task;

import onl.tesseract.srp.mail.domain.model.MailExpirationReport;
import onl.tesseract.srp.mail.domain.port.userside.MailExpirationService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.springframework.stereotype.Component;

import java.util.logging.Level;

/** Supprime périodiquement les lettres expirées. La tâche est démarrée par {@code MailProvider} après l'initialisation des beans. */
@Component
public class MailExpirationTask implements Runnable {
    private static final long INITIAL_DELAY_TICKS = 20L * 60;
    private static final long PERIOD_TICKS = 20L * 60 * 60;

    private final MailExpirationService mailExpirationService;
    private final Plugin plugin;

    public MailExpirationTask(MailExpirationService mailExpirationService, Plugin plugin) {
        this.mailExpirationService = mailExpirationService;
        this.plugin = plugin;
    }

    /** Programme la suppression toutes les heures, une première fois une minute après le démarrage. */
    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this, INITIAL_DELAY_TICKS, PERIOD_TICKS);
    }

    @Override
    public void run() {
        MailExpirationReport report = mailExpirationService.deleteExpiredMails();
        if (report.deletedCount() > 0) {
            plugin.getLogger().log(Level.INFO, "[mail] {0} lettre(s) expirée(s) supprimée(s).", report.deletedCount());
        }
        report.failures().forEach(failure ->
                plugin.getLogger().log(Level.SEVERE, "[mail] Une lettre expirée n'a pas pu être supprimée.", failure));
    }
}
