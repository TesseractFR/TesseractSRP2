package onl.tesseract.srp.market.adapter.userside.controller.menu;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Titre de fenêtre qui affiche une texture ItemsAdder : l'image de police est décalée vers la gauche jusqu'au bord
 * de la fenêtre, et couvre son fond. Sans l'image, le titre reste un texte simple.
 */
@Slf4j
public final class TexturedTitle {

    private TexturedTitle() {
    }

    /**
     * @param fontImageId identifiant de l'image de police, par exemple {@code tesseract:auction_house_menu}
     * @param offset      décalage en pixels qui ramène l'image au bord gauche de la fenêtre, depuis la position du titre
     * @param fallback    titre affiché si la texture est indisponible
     */
    public static Component create(String fontImageId, int offset, Component fallback) {
        try {
            // Le blanc laisse l'image intacte : la couleur grise par défaut des titres l'assombrirait.
            return Component.text(new FontImageWrapper(fontImageId).applyPixelsOffset(offset), NamedTextColor.WHITE);
        } catch (IllegalArgumentException unavailable) {
            log.warn("Texture de menu {} indisponible : {}", fontImageId, unavailable.getMessage());
            return fallback;
        }
    }
}
