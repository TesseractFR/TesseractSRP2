package onl.tesseract.srp.controller.scoreboard;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.List;

/** Contenu affichable dans le scoreboard d'un joueur. */
public interface ScoreboardPage {

    /** Titre affiché en haut du scoreboard. */
    Component getTitle();

    /**
     * Lignes à afficher pour ce joueur, de haut en bas. Le client n'en montre que 15.
     * Appelé à chaque rafraîchissement : ne doit lire que des données en mémoire ou en cache.
     */
    List<Component> buildLines(Player player);
}
