package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Les points de talent disponibles ne couvrent pas le prix du prochain niveau du talent. */
@Getter
public final class NotEnoughTalentPointsException extends JobException {
    private final JobName jobName;
    private final TalentName talentName;
    private final TalentPoints price;
    private final TalentPoints availablePoints;

    public NotEnoughTalentPointsException(JobName jobName, TalentName talentName, TalentPoints price,
                                          TalentPoints availablePoints) {
        super("Le talent " + talentName.value() + " du métier " + jobName.value() + " coûte " + price
                + " point(s), " + availablePoints.value() + " disponible(s)");
        this.jobName = jobName;
        this.talentName = talentName;
        this.price = price;
        this.availablePoints = availablePoints;
    }
}
