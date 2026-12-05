package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.serverside.JobTalentTreeRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Donne accès à l'arbre de talents des métiers.
 */
public class JobTalentTreeService {

    private final JobTalentTreeRepository jobTalentTreeRepository;

    public JobTalentTreeService(JobTalentTreeRepository jobTalentTreeRepository) {
        this.jobTalentTreeRepository = Objects.requireNonNull(jobTalentTreeRepository);
    }

    /**
     * Cherche l'arbre de talents d'un métier.
     *
     * @param jobName le métier
     * @return l'arbre de talents, ou vide si aucun arbre n'est défini pour ce métier
     * @throws InvalidJobConfigurationException si l'arbre défini est mal écrit
     */
    public Optional<TalentTree> findTalentTree(JobName jobName) {
        return jobTalentTreeRepository.findTalentTree(jobName);
    }
}
