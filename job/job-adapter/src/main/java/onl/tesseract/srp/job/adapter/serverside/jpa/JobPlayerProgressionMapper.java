package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntity;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerTalentProgressionEntity;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

import java.util.stream.Collectors;

/** Convertit l'entité JPA de progression d'un joueur dans un métier en modèle du domaine. */
public final class JobPlayerProgressionMapper {

    private JobPlayerProgressionMapper() {
    }

    /**
     * Construit la progression du domaine à partir de son entité. L'entité ne stocke pas encore le niveau ni
     * l'expérience : la progression lue est au niveau 1, sans expérience.
     *
     * @param entity l'entité lue en base
     * @return la progression correspondante
     */
    public static PlayerJobProgression toDomain(JobPlayerProgressionEntity entity) {
        return new PlayerJobProgression(
                new PlayerId(entity.getId().getPlayerUuid()),
                new JobName(entity.getId().getJobName()),
                JobLevel.FIRST,
                JobExperience.NONE,
                new TalentPoints(entity.getAvailableTalentPoint()),
                entity.getTalentProgressions().stream()
                        .collect(Collectors.toMap(
                                talentProgression -> new TalentName(talentProgression.getTalentName()),
                                JobPlayerTalentProgressionEntity::getLevel)));
    }
}
