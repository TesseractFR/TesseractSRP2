package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

/**
 * Port de lecture de la courbe de progression, commune à tous les métiers.
 */
public interface JobProgressionCurveRepository {
    /**
     * Donne la courbe de progression des métiers.
     *
     * @return la courbe configurée
     * @throws InvalidJobConfigurationException si la courbe est absente ou mal configurée ; aucune expérience ne
     *                                          peut alors faire passer de niveau
     */
    JobProgressionCurve getCurve();
}
