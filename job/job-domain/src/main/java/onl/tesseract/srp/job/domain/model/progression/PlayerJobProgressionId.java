package onl.tesseract.srp.job.domain.model.progression;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;

/**
 * Identifiant de la progression d'un joueur dans un métier.
 *
 * @param playerId le joueur
 * @param jobName  le métier
 */
public record PlayerJobProgressionId(@NonNull PlayerId playerId, @NonNull JobName jobName) {
}
