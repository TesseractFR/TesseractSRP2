package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntity;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntityKey;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerTalentProgressionEntity;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

import java.util.ArrayList;
import java.util.stream.Collectors;

/** Convertit la progression d'un joueur dans un métier entre son entité JPA et le modèle du domaine. */
public final class JobPlayerProgressionMapper {

    private JobPlayerProgressionMapper() {
    }

    /**
     * Construit la progression du domaine à partir de son entité. Les colonnes du niveau et de l'expérience ont
     * été ajoutées à une table qui avait déjà des lignes : MySQL les a remplies de 0, et un niveau 0 est lu
     * comme le niveau 1, celui de départ.
     *
     * @param entity l'entité lue en base
     * @return la progression correspondante
     */
    public static PlayerJobProgression toDomain(JobPlayerProgressionEntity entity) {
        return new PlayerJobProgression(
                new PlayerId(entity.getId().getPlayerUuid()),
                new JobName(entity.getId().getJobName()),
                new JobLevel(Math.max(entity.getLevel(), JobLevel.FIRST.value())),
                new JobExperience(entity.getExperience()),
                new TalentPoints(entity.getAvailableTalentPoint()),
                entity.getTalentProgressions().stream()
                        .collect(Collectors.toMap(
                                talentProgression -> new TalentName(talentProgression.getTalentName()),
                                JobPlayerTalentProgressionEntity::getLevel)));
    }

    /**
     * Construit l'entité d'une progression du domaine. Le total de points n'est plus lu, mais sa colonne est
     * toujours remplie : il vaut le niveau, puisque chaque niveau rapporte 1 point.
     *
     * @param progression la progression à enregistrer
     * @return l'entité correspondante
     */
    public static JobPlayerProgressionEntity toEntity(PlayerJobProgression progression) {
        return new JobPlayerProgressionEntity(
                new JobPlayerProgressionEntityKey(progression.getPlayerId().value(), progression.getJobName().value()),
                progression.getAvailableTalentPoints().value(),
                progression.getLevel().value(),
                progression.getLevel().value(),
                progression.getExperience().value(),
                progression.getTalentLevels().entrySet().stream()
                        .map(talentLevel -> new JobPlayerTalentProgressionEntity(
                                talentLevel.getKey().value(), talentLevel.getValue()))
                        .collect(Collectors.toCollection(ArrayList::new)));
    }

    /**
     * Copie une progression, pour que le cache ne partage jamais un objet avec ceux qui la modifient.
     *
     * @param progression la progression à copier
     * @return une progression égale et indépendante
     */
    public static PlayerJobProgression copyOf(PlayerJobProgression progression) {
        return new PlayerJobProgression(
                progression.getPlayerId(),
                progression.getJobName(),
                progression.getLevel(),
                progression.getExperience(),
                progression.getAvailableTalentPoints(),
                progression.getTalentLevels());
    }
}
