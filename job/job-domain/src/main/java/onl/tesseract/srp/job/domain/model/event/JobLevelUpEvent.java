package onl.tesseract.srp.job.domain.model.event;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.progression.JobLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

/**
 * Un joueur est monté de niveau dans un métier. Un gain d'XP qui fait passer plusieurs niveaux
 * ne publie qu'un événement, avec le niveau final.
 *
 * @param playerId              le joueur
 * @param jobName               le métier
 * @param level                 le niveau atteint
 * @param availableTalentPoints les points de talent que le joueur peut dépenser dans ce métier
 */
public record JobLevelUpEvent(
        @NonNull PlayerId playerId,
        @NonNull JobName jobName,
        @NonNull JobLevel level,
        @NonNull TalentPoints availableTalentPoints
) {
}
