package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Aucun des parents du talent n'a de niveau : le talent n'est pas encore achetable. */
@Getter
public final class TalentNotAccessibleException extends JobException {
    private final JobName jobName;
    private final TalentName talentName;

    public TalentNotAccessibleException(JobName jobName, TalentName talentName) {
        super("Le talent " + talentName.value() + " du métier " + jobName.value()
                + " demande d'abord un niveau dans l'un de ses parents");
        this.jobName = jobName;
        this.talentName = talentName;
    }
}
