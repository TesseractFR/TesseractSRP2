package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

/** Le joueur n'a pas assez de points de talent disponibles pour payer le niveau suivant d'un talent. */
@Getter
public final class NotEnoughTalentPointsException extends JobException {
    private final PlayerId player;
    private final JobName jobName;
    private final TalentName talentName;
    private final TalentPoints price;
    private final TalentPoints availablePoints;

    public NotEnoughTalentPointsException(PlayerId player, JobName jobName, TalentName talentName,
                                          TalentPoints price, TalentPoints availablePoints) {
        super("Le joueur " + player.value() + " a " + availablePoints.value() + " point(s) de talent dans le métier "
                + jobName.value() + " pour un prix de " + price.value() + " (talent " + talentName.value() + ")");
        this.player = player;
        this.jobName = jobName;
        this.talentName = talentName;
        this.price = price;
        this.availablePoints = availablePoints;
    }
}
