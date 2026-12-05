package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;

/**
 * Port de persistance de la progression d'un joueur dans un métier (niveau, expérience, points et niveaux de talent).
 */
public interface JobPlayerProgressionRepository {
    /**
     * Lit la progression d'un joueur dans un métier.
     *
     * @param player  le joueur
     * @param jobName le métier
     * @return la progression enregistrée ; si le joueur n'en a pas, la progression de départ
     *         ({@link PlayerJobProgression#start}). Ne renvoie jamais {@code null}.
     */
    PlayerJobProgression getPlayerJobProgression(PlayerId player, JobName jobName);

    /**
     * Enregistre la progression d'un joueur dans un métier, en remplaçant entièrement celle déjà enregistrée
     * pour ce joueur et ce métier (niveaux de talent compris). Une lecture qui suit renvoie la progression
     * enregistrée.
     *
     * @param progression la progression à enregistrer
     */
    void save(PlayerJobProgression progression);
}
