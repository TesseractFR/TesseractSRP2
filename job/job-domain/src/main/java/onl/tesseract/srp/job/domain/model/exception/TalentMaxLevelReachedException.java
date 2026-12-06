package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Le talent est déjà à son niveau maximal : aucun niveau ne peut plus être acheté. */
@Getter
public final class TalentMaxLevelReachedException extends JobException {
    private final JobName jobName;
    private final TalentName talentName;

    public TalentMaxLevelReachedException(JobName jobName, TalentName talentName) {
        super("Le talent " + talentName.value() + " du métier " + jobName.value() + " est déjà au niveau maximal");
        this.jobName = jobName;
        this.talentName = talentName;
    }
}
