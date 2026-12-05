package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Le métier ne définit aucun talent de ce nom. */
@Getter
public final class TalentNotFoundException extends JobException {
    private final JobName jobName;
    private final TalentName talentName;

    public TalentNotFoundException(JobName jobName, TalentName talentName) {
        super("Talent " + talentName.value() + " introuvable dans le métier " + jobName.value());
        this.jobName = jobName;
        this.talentName = talentName;
    }
}
