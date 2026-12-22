package onl.tesseract.srp.controller.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Affiche et met à jour le scoreboard de chaque joueur connecté. À utiliser depuis le thread principal.
 * Le choix de masquer le scoreboard survit à une déconnexion, mais pas à un redémarrage du serveur.
 */
@Component
public class ScoreboardDisplay {

    private final ScoreboardPage page;
    private final Map<UUID, SidebarView> viewsByPlayer = new HashMap<>();
    private final Set<UUID> playersHidingScoreboard = new HashSet<>();

    public ScoreboardDisplay(PlayerScoreboardPage page) {
        this.page = page;
    }

    /** Affiche le scoreboard à jour, sauf si le joueur l'a masqué. */
    public void refresh(Player player) {
        if (playersHidingScoreboard.contains(player.getUniqueId())) {
            return;
        }
        viewsByPlayer.computeIfAbsent(player.getUniqueId(), _ -> openView(player))
                .render(page.getTitle(), page.buildLines(player));
    }

    /**
     * Affiche le scoreboard s'il était masqué, le masque sinon.
     *
     * @return {@code true} si le scoreboard est maintenant affiché
     */
    public boolean toggle(Player player) {
        if (playersHidingScoreboard.remove(player.getUniqueId())) {
            refresh(player);
            return true;
        }
        playersHidingScoreboard.add(player.getUniqueId());
        viewsByPlayer.remove(player.getUniqueId());
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        return false;
    }

    /** Libère l'affichage d'un joueur qui se déconnecte, en gardant son choix de le masquer ou non. */
    public void close(Player player) {
        viewsByPlayer.remove(player.getUniqueId());
    }

    private static SidebarView openView(Player player) {
        SidebarView view = new SidebarView(Bukkit.getScoreboardManager());
        view.showTo(player);
        return view;
    }
}
