package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;

/** Titre des menus de shops : un fond ItemsAdder, dont l'image porte déjà le texte. */
final class ShopMenuTitle {
    /** Ramène le fond au bord gauche du coffre. */
    private static final int TEXTURE_OFFSET = -8;

    private ShopMenuTitle() {
    }

    /** @return le fond seul, ou un titre vide si le fond manque dans ItemsAdder */
    static Component create(String backgroundId) {
        return TexturedMenuTitle.create(backgroundId, "", TexturedMenuTitle.DEFAULT_TITLE_COLOR, 0, TEXTURE_OFFSET);
    }
}
