package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntity;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntityKey;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerTalentProgressionEntity;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.progression.JobLevel;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.talent.TalentName;

import java.util.ArrayList;
import java.util.stream.Collectors;

/** Convertit la progression d'un joueur dans un métier entre son entité JPA et le modèle du domaine. */
public final class JobPlayerProgressionMapper {

    private JobPlayerProgressionMapper() {
    }

    /**
     * Construit la progression du domaine à partir de son entité.
     *
     * @param entity l'entité lue en base
     * @return la progression correspondante
     */
    public static PlayerJobProgression toDomain(JobPlayerProgressionEntity entity) {
        return new PlayerJobProgression(
                new PlayerId(entity.getId().getPlayerUuid()),
                new JobName(entity.getId().getJobName()),
                new JobLevel(entity.getJobLevel()),
                new XPAmount(entity.getExperience()),
                new TalentPoints(entity.getAvailableTalentPoint()),
                entity.getTalentProgressions().stream()
                        .collect(Collectors.toMap(
                                talentProgression -> new TalentName(talentProgression.getTalentName()),
                                talentProgression-> toTalentLevel(talentProgression.getLevel())
                        ))
        );
    }

    private static TalentLevel toTalentLevel(int level) {
        return new TalentLevel(level);
    }

    /**
     * Construit l'entité à enregistrer à partir de la progression du domaine.
     *
     * @param progression la progression
     * @return l'entité correspondante
     */
    public static JobPlayerProgressionEntity toEntity(PlayerJobProgression progression) {
        return new JobPlayerProgressionEntity(
                new JobPlayerProgressionEntityKey(progression.getPlayerId().value(), progression.getJobName().value()),
                progression.getLevel().value(),
                progression.getExperience().value(),
                progression.getAvailableTalentPoints().value(),
                progression.getTotalTalentPoints().value(),
                progression.getTalentLevels().entrySet().stream()
                        .map(entry -> new JobPlayerTalentProgressionEntity(entry.getKey().value(), entry.getValue().value()))
                        .collect(Collectors.toCollection(ArrayList::new))
        );
    }
}
