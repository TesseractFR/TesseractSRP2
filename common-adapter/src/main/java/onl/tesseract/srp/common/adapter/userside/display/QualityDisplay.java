package onl.tesseract.srp.common.adapter.userside.display;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.enums.Quality;

import java.util.Arrays;

/** Libellé et couleur affichés pour chaque {@link Quality} d'objet. */
public enum QualityDisplay {
    POOR(Quality.POOR, "Médiocre", NamedTextColor.RED),
    NORMAL(Quality.NORMAL, "Normale", NamedTextColor.WHITE),
    GOOD(Quality.GOOD, "Bonne", NamedTextColor.GREEN),
    VERY_GOOD(Quality.VERY_GOOD, "Très bonne", NamedTextColor.AQUA),
    EXCEPTIONAL(Quality.EXCEPTIONAL, "Exceptionnelle", NamedTextColor.GOLD);

    private final Quality quality;
    private final String label;
    private final NamedTextColor color;

    QualityDisplay(Quality quality, String label, NamedTextColor color) {
        this.quality = quality;
        this.label = label;
        this.color = color;
    }

    /**
     * Renvoie l'affichage d'une qualité.
     *
     * @param quality qualité à afficher
     * @return l'affichage de cette qualité, jamais vide
     * @throws IllegalArgumentException si la qualité n'a pas d'affichage défini
     */
    public static QualityDisplay from(Quality quality) {
        return Arrays.stream(QualityDisplay.values())
                .filter(display -> display.quality == quality)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Qualité non prise en charge : " + quality));
    }

    public String label() {
        return label;
    }

    public NamedTextColor color() {
        return color;
    }
}
