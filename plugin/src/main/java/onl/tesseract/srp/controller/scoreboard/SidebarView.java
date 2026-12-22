package onl.tesseract.srp.controller.scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.List;

/**
 * Scoreboard propre à un joueur, affiché à droite de son écran.
 * Seules les lignes modifiées sont renvoyées au client.
 */
class SidebarView {

    private static final String OBJECTIVE_NAME = "srp_sidebar";

    private final Scoreboard scoreboard;
    private final Objective objective;
    private Component displayedTitle = Component.empty();
    private List<Component> displayedLines = List.of();

    SidebarView(ScoreboardManager scoreboardManager) {
        this.scoreboard = scoreboardManager.getNewScoreboard();
        this.objective = scoreboard.registerNewObjective(OBJECTIVE_NAME, Criteria.DUMMY, displayedTitle);
        this.objective.numberFormat(NumberFormat.blank());
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

    void showTo(Player player) {
        player.setScoreboard(scoreboard);
    }

    void render(Component title, List<Component> lines) {
        if (!title.equals(displayedTitle)) {
            objective.displayName(title);
            displayedTitle = title;
        }
        for (int index = 0; index < lines.size(); index++) {
            if (index >= displayedLines.size() || !lines.get(index).equals(displayedLines.get(index))) {
                renderLine(index, lines.get(index));
            }
        }
        for (int index = lines.size(); index < displayedLines.size(); index++) {
            scoreboard.resetScores(entryName(index));
        }
        displayedLines = List.copyOf(lines);
    }

    /** Le client trie les lignes par score décroissant : le score négatif garde l'ordre de la page. */
    private void renderLine(int index, Component line) {
        var score = objective.getScore(entryName(index));
        score.setScore(-index);
        score.customName(line);
    }

    private static String entryName(int index) {
        return "line_" + index;
    }
}
