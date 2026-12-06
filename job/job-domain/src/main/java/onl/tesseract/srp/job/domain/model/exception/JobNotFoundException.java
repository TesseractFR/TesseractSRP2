package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.JobName;

/** Aucun métier chargé ne porte ce nom. */
@Getter
public final class JobNotFoundException extends JobException {
    private final JobName jobName;

    public JobNotFoundException(JobName jobName) {
        super("Métier introuvable : " + jobName.value());
        this.jobName = jobName;
    }
}
