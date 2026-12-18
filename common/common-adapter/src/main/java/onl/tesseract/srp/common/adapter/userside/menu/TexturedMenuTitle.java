package onl.tesseract.srp.common.adapter.userside.menu;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

/**
 * Compose le titre d'un menu texturé ItemsAdder : l'image de fond suivie du titre, chacun décalé en pixels.
 * <p>
 * Le titre est composé à la création du menu et passé tel quel à l'inventaire, ce qui évite d'ouvrir
 * d'abord un coffre vanilla puis de le retitrer (flash visible côté joueur).
 * <p>
 * La formule de décalage reprend celle de {@code TexturedInventoryWrapper} d'ItemsAdder ;
 * elle est à revérifier à chaque montée de version d'ItemsAdder.
 */
@Slf4j
public final class TexturedMenuTitle {

    /** Gris des titres d'inventaire vanilla. */
    public static final TextColor DEFAULT_TITLE_COLOR = TextColor.color(0x404040);

    private TexturedMenuTitle() {
    }

    /**
     * Crée le titre texturé. Si l'image de fond est introuvable, renvoie le titre brut sans fond.
     *
     * @param backgroundNamespaceId identifiant ItemsAdder de l'image de fond ({@code namespace:id})
     * @param rawTitle              texte du titre
     * @param titleColor            couleur du texte du titre
     * @param titleOffset           décalage en pixels du texte du titre
     * @param textureOffset         décalage en pixels de l'image de fond
     * @return le composant du titre
     */
    public static Component create(String backgroundNamespaceId, String rawTitle, TextColor titleColor,
                                   int titleOffset, int textureOffset) {
        try {
            FontImageWrapper background = new FontImageWrapper(backgroundNamespaceId);
            return Component.empty()
                    .append(Component.text(background.applyPixelsOffset(textureOffset), NamedTextColor.WHITE))
                    .append(Component.text(FontImageWrapper.applyPixelsOffsetToString(rawTitle,
                            titleOffset - textureOffset - background.getWidth()), titleColor));
        } catch (IllegalArgumentException e) {
            log.warn("Menu built without background: {}", e.getMessage());
            return Component.text(rawTitle);
        }
    }
}
