package onl.tesseract.srp.controller.hud;

import lombok.NonNull;
import org.springframework.stereotype.Component;

/** Largeur d'un texte dans la police vanilla, pour les caractères des données de vol (lettres courantes, chiffres, tiret). */
@Component
public class VanillaTextWidthCalculator {

    /** @return la largeur en pixels, espace de fin de chaque caractère compris */
    public int calculateWidth(@NonNull String text) {
        return text.chars().map(this::characterWidth).sum();
    }

    private int characterWidth(int character) {
        return switch (character) {
            case 'i', ':', '|' -> 2;
            case 'l' -> 3;
            case 't', ' ' -> 4;
            default -> 6;
        };
    }
}
