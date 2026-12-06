package onl.tesseract.srp.job.domain.model.talent;

/**
 * Valeur d'un bonus de talent, par exemple 0,05 pour +5 % de chance de loot.
 * Les bonus d'un même type s'additionnent ; la valeur n'est jamais négative.
 */
public record TalentBonusValue(double value) {

    /** Bonus nul, celui d'un talent jamais acheté. */
    public static final TalentBonusValue ZERO = new TalentBonusValue(0);

    public TalentBonusValue {
        if (value < 0) {
            throw new IllegalArgumentException("La valeur d'un bonus de talent ne peut pas être négative : " + value);
        }
    }

    /**
     * Additionne deux bonus du même type.
     *
     * @param other le bonus ajouté
     * @return la somme des deux bonus
     */
    public TalentBonusValue add(TalentBonusValue other) {
        return new TalentBonusValue(value + other.value);
    }

    /**
     * Donne le multiplicateur correspondant à ce bonus : 1 plus sa valeur (+15 % donne ×1,15).
     *
     * @return le multiplicateur, au moins 1
     */
    public double toMultiplier() {
        return 1 + value;
    }
}
