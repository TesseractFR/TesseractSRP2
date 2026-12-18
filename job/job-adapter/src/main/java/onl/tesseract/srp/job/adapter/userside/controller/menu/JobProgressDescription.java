package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.job.domain.model.progression.JobExperienceProgress;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

import static net.kyori.adventure.text.Component.text;

/**
 * Présentation de la progression d'un joueur dans un métier, commune aux menus de métiers.
 * <p>
 * Cette classe vit dans l'adapter parce que le domaine ne formate jamais de message pour le joueur.
 */
public final class JobProgressDescription {

    private static final int EXPERIENCE_GAUGE_SIZE = 10;

    private JobProgressDescription() {
    }

    /**
     * Décrit le niveau, l'XP et les points de talent du joueur dans un métier.
     *
     * @param progress     l'avancement du joueur dans le métier
     * @param talentPoints les points de talent qu'il peut dépenser
     * @return les lignes de description, à compléter
     */
    public static ItemLoreBuilder describe(JobExperienceProgress progress, TalentPoints talentPoints) {
        return new ItemLoreBuilder()
                .newline()
                .addField(text("Niveau"), text(progress.level().value(), NamedTextColor.GOLD))
                .addField(text("XP"), experienceOf(progress))
                .addField(text("À dépenser"), text(pointsOf(talentPoints.value()),
                        talentPoints.value() > 0 ? NamedTextColor.GREEN : NamedTextColor.GRAY));
    }

    /**
     * Dessine une jauge, par exemple « ■■■■■ » dont deux carrés dorés pour 2 sur 5.
     *
     * @param filled le nombre de carrés remplis
     * @param size   le nombre total de carrés
     * @return la jauge
     */
    public static Component gauge(int filled, int size) {
        return text("■".repeat(filled), NamedTextColor.GOLD)
                .append(text("■".repeat(size - filled), NamedTextColor.DARK_GRAY));
    }

    /**
     * Donne un nombre de points de talent accordé, par exemple « 1 point » ou « 3 points ».
     *
     * @param points le nombre de points
     * @return le texte affiché au joueur
     */
    public static String pointsOf(int points) {
        return points + (points > 1 ? " points" : " point");
    }

    private static Component experienceOf(JobExperienceProgress progress) {
        if (progress.maxLevel()) {
            return text("Niveau maximal", NamedTextColor.GOLD);
        }
        int experience = progress.experience().value();
        int requiredExperience = progress.requiredExperience().value();
        return gauge(experience * EXPERIENCE_GAUGE_SIZE / requiredExperience, EXPERIENCE_GAUGE_SIZE)
                .append(text(" " + experience + " / " + requiredExperience, NamedTextColor.WHITE));
    }
}
