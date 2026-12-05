package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

/** Le joueur a déjà le talent à son niveau maximal. */
@Getter
public final class TalentMaxLevelReachedException extends JobException {
    private final PlayerId player;
    private final JobName jobName;
    private final TalentName talentName;
    private final int maxLevel;

    public TalentMaxLevelReachedException(PlayerId player, JobName jobName, TalentName talentName, int maxLevel) {
        super("Le joueur " + player.value() + " a déjà le talent " + talentName.value() + " du métier "
                + jobName.value() + " à son niveau maximal (" + maxLevel + ")");
        this.player = player;
        this.jobName = jobName;
        this.talentName = talentName;
        this.maxLevel = maxLevel;
    }
}
