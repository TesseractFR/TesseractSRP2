package onl.tesseract.srp.controller.hud;

import net.kyori.adventure.text.format.TextColor;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;

/**
 * Remplissage de la jauge des boosts, en éclairs.
 *
 * @param fullBolts        nombre d'éclairs pleins
 * @param chargingProgress progression de l'éclair suivant, de 0 à 1
 */
record ElytraBoostGaugeFill(int fullBolts, double chargingProgress) {

    static final int BOLT_COUNT = 10;
    private static final TextColor EMPTY_COLOR = TextColor.color(255, 90, 80);
    private static final TextColor HALF_COLOR = TextColor.color(255, 225, 90);
    /** Même teinte que les éclairs pleins de l'image. */
    private static final TextColor FULL_COLOR = TextColor.color(140, 255, 130);

    static ElytraBoostGaugeFill of(ElytraHudState state) {
        if (!state.isRecharging()) {
            return new ElytraBoostGaugeFill(BOLT_COUNT, 0);
        }
        double charges = Math.max(0, state.charges()) + Math.clamp(state.rechargeProgress(), 0.0, 1.0);
        double level = charges * BOLT_COUNT / state.maxCharges();
        int fullBolts = Math.min(BOLT_COUNT - 1, (int) level);
        return new ElytraBoostGaugeFill(fullBolts, Math.clamp(level - fullBolts, 0.0, 1.0));
    }

    boolean isFull() {
        return fullBolts == BOLT_COUNT;
    }

    /** Couleur de l'éclair en recharge : du rouge au jaune, puis du jaune au vert. */
    TextColor chargingColor() {
        float progress = (float) chargingProgress * 2;
        return progress < 1
                ? TextColor.lerp(progress, EMPTY_COLOR, HALF_COLOR)
                : TextColor.lerp(progress - 1, HALF_COLOR, FULL_COLOR);
    }
}
