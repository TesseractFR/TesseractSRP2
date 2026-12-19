package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;

/**
 * Port de stockage de la progression d'un joueur dans un métier (niveau, XP, points et niveaux de talent).
 * {@link #findById} renvoie vide pour un joueur qui n'a encore jamais pratiqué le métier.
 */
public interface JobPlayerProgressionRepository extends Repository<PlayerJobProgression, PlayerJobProgressionId> {
}
