package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;

/** Titre des menus du courrier : un fond ItemsAdder, et un texte calé dans l'étiquette claire en haut du fond. */
final class MailMenuTitle {
    /** Ramène le fond au bord gauche du coffre. */
    private static final int TEXTURE_OFFSET = -8;
    /** Place le texte à 9 pixels du bord gauche, pour un fond dont l'image fait exactement la largeur du coffre. */
    private static final int TITLE_OFFSET = -8;

    private MailMenuTitle() {
    }

    /** @return le titre sur son fond, ou le texte seul si le fond manque dans ItemsAdder */
    static Component create(String backgroundId, String title) {
        return TexturedMenuTitle.create(backgroundId, title, TexturedMenuTitle.DEFAULT_TITLE_COLOR, TITLE_OFFSET, TEXTURE_OFFSET);
    }
}
