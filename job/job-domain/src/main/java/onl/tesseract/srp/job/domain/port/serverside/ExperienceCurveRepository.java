package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.job.domain.model.progression.ExperienceCurve;

/**
 * Port de lecture de la courbe d'XP commune à tous les métiers.
 */
public interface ExperienceCurveRepository {

    /**
     * Lit la courbe d'XP.
     *
     * @return la courbe d'XP, jamais {@code null}
     */
    ExperienceCurve getExperienceCurve();
}
