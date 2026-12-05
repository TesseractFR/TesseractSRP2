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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "t_job_player_talent_progressions", joinColumns = {@JoinColumn(name = "player_id"), @JoinColumn(name = "job_name")})
    private List<JobPlayerTalentProgressionEntity> talentProgressions;
}
