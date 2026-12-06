package onl.tesseract.srp.job.adapter.serverside.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "t_job_player_progression")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobPlayerProgressionEntity {

    @EmbeddedId
    private JobPlayerProgressionEntityKey id;

    private int availableTalentPoint;

    /** Plus lu : le total de points vaut le niveau. Toujours écrit, la colonne étant non nulle sans défaut. */
    private int totalTalentPoint;

    /** Colonne ajoutée après les premières lignes, qui valent 0 : voir {@code JobPlayerProgressionMapper}. */
    private int level;

    private long experience;

    /**
     * Les colonnes de jointure nomment la colonne de clé qu'elles visent : sans {@code referencedColumnName},
     * Hibernate les associe dans l'ordre alphabétique des attributs de la clé ({@code jobName}, puis
     * {@code playerUuid}), ce qui mettait le métier dans {@code player_id} et le joueur dans {@code job_name}.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "t_job_player_talent_progressions", joinColumns = {
            @JoinColumn(name = "player_id", referencedColumnName = "playerUuid"),
            @JoinColumn(name = "job_name", referencedColumnName = "jobName")})
    private List<JobPlayerTalentProgressionEntity> talentProgressions;
}
