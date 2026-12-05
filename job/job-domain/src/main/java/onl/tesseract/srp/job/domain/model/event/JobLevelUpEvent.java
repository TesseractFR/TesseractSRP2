package onl.tesseract.srp.job.domain.model.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;

/**
 * Un joueur a atteint un nouveau niveau dans un métier, et gagné le point de talent qui l'accompagne.
 * Un gain d'expérience qui fait passer plusieurs niveaux publie un événement par niveau atteint.
 *
 * @param playerId le joueur
 * @param jobName  le métier
 * @param newLevel le niveau atteint
 */
public record JobLevelUpEvent(PlayerId playerId, JobName jobName, JobLevel newLevel) {
}
