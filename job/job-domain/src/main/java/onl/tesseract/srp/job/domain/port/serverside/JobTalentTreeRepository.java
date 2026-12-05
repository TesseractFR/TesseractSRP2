package onl.tesseract.srp.job.domain.port.serverside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;

import java.util.Optional;

/**
 * Port de lecture de l'arbre de talents d'un métier, c'est-à-dire sa disposition dans le menu.
 */
public interface JobTalentTreeRepository {

    /**
     * Cherche l'arbre de talents d'un métier.
     *
     * @param jobName le métier
     * @return l'arbre de talents, ou vide si aucun arbre n'est défini pour ce métier
     * @throws InvalidJobConfigurationException si l'arbre défini est mal écrit
     */
    Optional<TalentTree> findTalentTree(JobName jobName);
}
