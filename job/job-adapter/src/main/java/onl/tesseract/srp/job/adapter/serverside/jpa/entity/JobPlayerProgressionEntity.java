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

    /** Niveau de métier ; les lignes antérieures à son ajout démarrent au niveau 1. */
    @Column(columnDefinition = "integer not null default 1")
    private int jobLevel;

    /** XP accumulée vers le niveau suivant. */
    @Column(columnDefinition = "integer not null default 0")
    private int experience;

    private int availableTalentPoint;

    /** Total des points gagnés, déduit du niveau ; conservé pour la colonne existante. */
    private int totalTalentPoint;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "t_job_player_talent_progressions", joinColumns = {@JoinColumn(name = "player_id"), @JoinColumn(name = "job_name")})
    private List<JobPlayerTalentProgressionEntity> talentProgressions;
}
