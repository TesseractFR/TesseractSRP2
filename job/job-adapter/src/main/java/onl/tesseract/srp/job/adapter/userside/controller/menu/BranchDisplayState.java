package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;

/** État d'une branche de l'arbre, avec sa couleur et son libellé dans la légende. */
public enum BranchDisplayState {
    BOUGHT(NamedTextColor.GOLD, "Talent acheté"),
    ACCESSIBLE(NamedTextColor.DARK_GREEN, "Talent accessible"),
    LOCKED(NamedTextColor.DARK_GRAY, "Talent verrouillé");

    private final NamedTextColor color;
    private final String label;

    BranchDisplayState(NamedTextColor color, String label) {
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
