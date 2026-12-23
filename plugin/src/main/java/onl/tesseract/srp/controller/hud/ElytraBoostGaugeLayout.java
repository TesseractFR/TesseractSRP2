package onl.tesseract.srp.controller.hud;

/**
 * Décalages en pixels de la jauge des boosts dans une barre d'action centrée.
 * <p>
 * La jauge est placée avant le texte, et ses décalages se compensent : la ligne garde la largeur du texte seul,
 * qui reste donc centré.
 *
 * @param textWidth  largeur du texte qui suit la jauge, 0 s'il n'y en a pas
 * @param digitCount nombre de chiffres du nombre de boosts
 */
record ElytraBoostGaugeLayout(int textWidth, int digitCount) {

    /** Largeur de l'image, plus le pixel que le client ajoute après chaque caractère. */
    static final int GAUGE_ADVANCE = 81;
    static final int DIGIT_ADVANCE = 7;
    static final int CHARGING_BOLT_ADVANCE = 7;
    /** Largeur occupée par chaque éclair dans l'image de la jauge. */
    private static final int BOLT_WIDTH = 8;
    /** Écart entre le centre de l'écran et le bord gauche de la barre de nourriture. */
    private static final int FOOD_BAR_OFFSET = 10;
    private static final int COUNT_MARGIN = 4;

    int shiftToGauge() {
        return textWidth / 2 + FOOD_BAR_OFFSET;
    }

    /** Recule de la fin de la jauge à l'éclair en recharge. Les éclairs se remplissent de droite à gauche. */
    int shiftToChargingBolt(int fullBolts) {
        return -(BOLT_WIDTH + BOLT_WIDTH * fullBolts);
    }

    /** Ramène de l'éclair en recharge à la fin de la jauge. */
    int shiftBackToGaugeEnd(int fullBolts) {
        return -shiftToChargingBolt(fullBolts) - CHARGING_BOLT_ADVANCE;
    }

    int shiftToCount() {
        return COUNT_MARGIN;
    }

    int shiftBackToText() {
        return -(shiftToGauge() + GAUGE_ADVANCE + shiftToCount() + DIGIT_ADVANCE * digitCount);
    }
}
