package onl.tesseract.srp.controller.hud;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;

import java.util.Optional;

/**
 * Jauge des boosts d'élytres : dix éclairs au-dessus de la barre de nourriture, suivis du nombre de boosts.
 * L'éclair en recharge passe du rouge au vert.
 */
@Slf4j
@org.springframework.stereotype.Component
@RequiredArgsConstructor
public class ElytraBoostGauge {

    private static final String GAUGE_IMAGE_PREFIX = "tesseract:elytra_boost_gauge_";
    /** Jauge dont l'éclair en recharge est laissé vide, pour y poser l'éclair coloré. */
    private static final String CHARGING_GAUGE_IMAGE_PREFIX = "tesseract:elytra_boost_gauge_charging_";
    private static final String CHARGING_BOLT_IMAGE = "tesseract:elytra_boost_charging_bolt";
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
        return createBolts(ElytraBoostGaugeFill.of(state), layout)
                .flatMap(bolts -> findCountImages(count)
                        .map(digits -> Component.text()
                                // L'ombre est déjà dessinée dans les images
                                .color(NamedTextColor.WHITE).shadowColor(ShadowColor.none())
                                .append(createShift(layout.shiftToGauge()), bolts,
                                        createShift(layout.shiftToCount()), Component.text(digits),
                                        createShift(layout.shiftBackToText()))
                                .build()));
    }

    private Optional<Component> createBolts(ElytraBoostGaugeFill fill, ElytraBoostGaugeLayout layout) {
        if (fill.isFull()) {
            return findImage(GAUGE_IMAGE_PREFIX + fill.fullBolts()).map(Component::text);
        }
        return findImage(CHARGING_GAUGE_IMAGE_PREFIX + fill.fullBolts())
                .flatMap(gauge -> findImage(CHARGING_BOLT_IMAGE)
                        .map(bolt -> Component.textOfChildren(Component.text(gauge),
                                createShift(layout.shiftToChargingBolt(fill.fullBolts())),
                                Component.text(bolt, fill.chargingColor()),
                                createShift(layout.shiftBackToGaugeEnd(fill.fullBolts())))));
    }

    private Component createShift(int pixels) {
        return Component.text(fontImagePort.createShift(pixels));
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
