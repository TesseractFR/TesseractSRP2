package onl.tesseract.srp.job.domain.model.talent;

/** Effet d'un talent sur l'objet qu'il vise. */
public enum Bonus {
    /**
     * Augmente la chance d'obtenir l'objet. Sans aucun de ces talents, la chance vaut 0 : le premier talent de ce
     * type acheté pour un objet le débloque.
     */
    LOOT_CHANCE,
    /** Augmente la chance de monter la qualité de l'objet obtenu. */
    QUALITY,
    /** Augmente l'expérience de métier gagnée en obtenant l'objet. */
    XP,
    /** Augmente l'argent gagné en livrant l'objet. */
    MONEY
}
