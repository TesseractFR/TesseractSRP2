package onl.tesseract.srp.controller.hud;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import lombok.NonNull;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Images de police fournies par ItemsAdder, relues à chaque appel pour suivre ses rechargements. */
@Component
public class ItemsAdderFontImagePort implements FontImagePort {

    private static final String MARKER = "|";

    @Override
    public Optional<String> findImage(@NonNull String imageId) {
        try {
            return Optional.of(new FontImageWrapper(imageId).getString());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * ItemsAdder encadre le texte reçu : le décalage avant, puis le décalage inverse après.
     * Seul le premier est gardé, sinon la suite de la ligne reviendrait à sa place.
     */
    @Override
    public String createShift(int pixels) {
        String shiftedMarker = FontImageWrapper.applyPixelsOffsetToString(MARKER, pixels);
        return shiftedMarker.substring(0, shiftedMarker.indexOf(MARKER));
    }
}
