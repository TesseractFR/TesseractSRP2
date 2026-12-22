package onl.tesseract.srp.controller.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.controller.scoreboard.ScoreboardDisplay;
import org.bukkit.entity.Player;

/** Affiche ou masque le scoreboard du joueur. */
@org.springframework.stereotype.Component
@Command(name = "scoreboard", playerOnly = true)
public class ScoreboardCommand extends CommandContext {

    private final ScoreboardDisplay scoreboardDisplay;

    public ScoreboardCommand(SrpCommandInstanceProvider provider, ScoreboardDisplay scoreboardDisplay) {
        super(provider);
        this.scoreboardDisplay = scoreboardDisplay;
    }

    @CommandBody
    public void toggleScoreboard(Player sender) {
        String message = scoreboardDisplay.toggle(sender) ? "Scoreboard affiché." : "Scoreboard masqué.";
        sender.sendMessage(Component.text(message, NamedTextColor.GRAY));
    }
}
