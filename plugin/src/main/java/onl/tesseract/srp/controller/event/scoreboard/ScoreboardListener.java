package onl.tesseract.srp.controller.event.scoreboard;

import onl.tesseract.srp.controller.scoreboard.ScoreboardDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

/** Affiche le scoreboard dès la connexion et le libère à la déconnexion. */
@Component
public class ScoreboardListener implements Listener {

    private final ScoreboardDisplay scoreboardDisplay;

    public ScoreboardListener(ScoreboardDisplay scoreboardDisplay) {
        this.scoreboardDisplay = scoreboardDisplay;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        scoreboardDisplay.refresh(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        scoreboardDisplay.close(event.getPlayer());
    }
}
