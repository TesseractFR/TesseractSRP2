package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;

/**
 * État d'un talent tel qu'il est présenté au joueur dans le menu des compétences.
 * <p>
 * Chaque état porte la couleur et le libellé affichés, pour que le joueur repère d'un coup d'œil
 * ce qu'il peut acheter.
 */
public enum TalentDisplayState {
    MAXED(NamedTextColor.GOLD, "Niveau maximal atteint"),
    UPGRADABLE(NamedTextColor.GREEN, "Clic pour améliorer"),
    TOO_EXPENSIVE(NamedTextColor.YELLOW, "Points de talent insuffisants"),
    LOCKED(NamedTextColor.DARK_GRAY, "Débloque d'abord un talent parent");

    private final NamedTextColor color;
    private final String label;

    TalentDisplayState(NamedTextColor color, String label) {
        this.color = color;
        this.label = label;
    }

    public NamedTextColor color() {
        return color;
    }

    public String label() {
        return label;
    }
}
