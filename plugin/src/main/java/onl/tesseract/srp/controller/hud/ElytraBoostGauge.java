package onl.tesseract.srp.controller.hud;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;

import java.util.Optional;

/** Jauge des boosts d'élytres : dix éclairs au-dessus de la barre de nourriture, suivis du nombre de boosts. */
@Slf4j
@org.springframework.stereotype.Component
@RequiredArgsConstructor
public class ElytraBoostGauge {

    /** Dix éclairs, allumés par moitié. */
    private static final int FULL_LEVEL = 20;
    private static final String GAUGE_IMAGE_PREFIX = "tesseract:elytra_boost_gauge_";
    private static final String DIGIT_IMAGE_PREFIX = "tesseract:elytra_boost_digit_";

    private final FontImagePort fontImagePort;
    private boolean missingImageLogged;

    /**
     * Crée la jauge à placer juste avant le texte de la barre d'action, dont elle ne change pas la largeur.
     *
     * @param textWidth largeur en pixels de ce texte, 0 s'il n'y en a pas
     * @return la jauge, vide si une de ses images n'est pas chargée
     */
    public Optional<Component> createGauge(@NonNull ElytraHudState state, int textWidth) {
        String count = String.valueOf(Math.max(0, state.charges()));
        ElytraBoostGaugeLayout layout = new ElytraBoostGaugeLayout(textWidth, count.length());
        return findImage(GAUGE_IMAGE_PREFIX + calculateLevel(state.charges(), state.maxCharges()))
                .flatMap(gauge -> findCountImages(count)
                        .map(digits -> fontImagePort.createShift(layout.shiftToGauge()) + gauge
                                + fontImagePort.createShift(layout.shiftToCount()) + digits
                                + fontImagePort.createShift(layout.shiftBackToText())))
                // L'ombre est déjà dessinée dans les images
                .map(line -> Component.text(line, NamedTextColor.WHITE).shadowColor(ShadowColor.none()));
    }

    /** Une jauge n'est vide que sans boost, et pleine qu'avec tous les boosts. */
    int calculateLevel(int charges, int maxCharges) {
        if (charges <= 0) {
            return 0;
        }
        if (charges >= maxCharges) {
            return FULL_LEVEL;
        }
        return Math.min(FULL_LEVEL - 1, Math.ceilDiv(FULL_LEVEL * charges, maxCharges));
    }

    private Optional<String> findCountImages(String count) {
        StringBuilder images = new StringBuilder();
        for (char digit : count.toCharArray()) {
            Optional<String> image = findImage(DIGIT_IMAGE_PREFIX + digit);
            if (image.isEmpty()) {
                return Optional.empty();
            }
            image.ifPresent(images::append);
        }
        return Optional.of(images.toString());
    }

    private Optional<String> findImage(String imageId) {
        Optional<String> image = fontImagePort.findImage(imageId);
        // L'affichage est rafraîchi plusieurs fois par seconde : un seul avertissement suffit
        if (image.isEmpty() && !missingImageLogged) {
            missingImageLogged = true;
            log.warn("Image ItemsAdder {} introuvable : les boosts des ailes sont affichés en texte", imageId);
        }
        return image;
    }
}
