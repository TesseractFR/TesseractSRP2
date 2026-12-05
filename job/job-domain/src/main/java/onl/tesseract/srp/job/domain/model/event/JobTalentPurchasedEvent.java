package onl.tesseract.srp.job.domain.model.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/**
 * Un joueur a acheté un niveau de talent dans un métier.
 *
 * @param playerId    le joueur
 * @param jobName     le métier
 * @param talentName  le talent
 * @param talentLevel le niveau du talent après l'achat
 */
public record JobTalentPurchasedEvent(PlayerId playerId, JobName jobName, TalentName talentName, int talentLevel) {
}
