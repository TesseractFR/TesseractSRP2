package onl.tesseract.srp.controller.hud;

import lombok.NonNull;

import java.util.Optional;

/** Images insérées dans une ligne de texte, et décalages en pixels pour les placer. */
public interface FontImagePort {

    /**
     * @param imageId identifiant de l'image ({@code namespace:id})
     * @return le texte qui affiche l'image, vide si l'image n'est pas chargée
     */
    Optional<String> findImage(@NonNull String imageId);

    /**
     * @param pixels décalage vers la droite, ou vers la gauche s'il est négatif
     * @return un texte invisible qui décale toute la suite de la ligne
     */
    String createShift(int pixels);
}
