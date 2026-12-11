package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;

/**
 * Port de stockage de la progression d'un joueur dans un métier (niveau, XP, points et niveaux de talent).
 */
public interface JobPlayerProgressionRepository {
    /**
     * Lit la progression d'un joueur dans un métier.
     *
     * @param player  le joueur
     * @param jobName le métier
     * @return la progression enregistrée ; si le joueur n'en a pas, celle d'un débutant
     *         (niveau 1, aucune XP, 1 point de talent, aucun talent). Ne renvoie jamais {@code null}.
     */
    PlayerJobProgression getPlayerJobProgression(PlayerId player, JobName jobName);

    /**
     * Enregistre la progression d'un joueur dans un métier.
     *
     * @param player      le joueur
     * @param progression la progression à enregistrer
     * @return la progression enregistrée
     */
    PlayerJobProgression save(PlayerId player, PlayerJobProgression progression);

}
