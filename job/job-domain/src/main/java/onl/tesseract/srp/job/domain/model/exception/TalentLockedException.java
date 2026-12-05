package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Le joueur n'a pas encore acquis tous les talents prérequis du talent qu'il veut acheter. */
@Getter
public final class TalentLockedException extends JobException {
    private final PlayerId player;
    private final JobName jobName;
    private final TalentName talentName;

    public TalentLockedException(PlayerId player, JobName jobName, TalentName talentName) {
        super("Le joueur " + player.value() + " n'a pas les prérequis du talent " + talentName.value()
                + " du métier " + jobName.value());
        this.player = player;
        this.jobName = jobName;
        this.talentName = talentName;
    }
}
