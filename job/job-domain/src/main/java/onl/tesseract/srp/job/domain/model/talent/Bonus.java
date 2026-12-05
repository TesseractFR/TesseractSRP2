package onl.tesseract.srp.job.domain.model.talent;

/** Effet d'un talent sur l'objet qu'il vise. */
public enum Bonus {
    /** Rend l'objet récoltable : tant que le talent n'est pas acheté, l'objet ne tombe jamais. */
    UNLOCK,
    /** Augmente la chance d'obtenir l'objet. */
    LOOT_CHANCE,
    /** Augmente la chance de monter la qualité de l'objet obtenu. */
    QUALITY,
    /** Augmente l'expérience de métier gagnée en obtenant l'objet. */
    XP,
    /** Augmente l'argent gagné en livrant l'objet. */
    MONEY
}
