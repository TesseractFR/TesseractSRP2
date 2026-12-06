package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.Talents;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Définition d'un métier : les objets qu'il récolte, ses talents et les sources qu'il exploite. La courbe de
 * progression, commune à tous les métiers, n'en fait pas partie.
 *
 * @param jobName        nom technique du métier
 * @param jobDisplayName nom affiché aux joueurs
 * @param items          objets récoltables, chacun déclaré une seule fois
 * @param talents        talents de l'arbre du métier
 * @param sources        sources exploitées et objets qu'elles peuvent donner
 */
public record Job(
        JobName jobName,
        JobDisplayName jobDisplayName,
        List<JobItem> items,
        Talents talents,
        Sources sources
) {

    /**
     * @throws InvalidJobConfigurationException si un objet est déclaré deux fois, si un talent ou une source vise
     *                                          un objet non déclaré, si un objet n'a aucun talent
     *                                          {@link Bonus#LOOT_CHANCE} (il ne pourrait jamais être obtenu), si
     *                                          un talent a un parent inconnu, ou si un talent ne peut jamais
     *                                          devenir achetable
     */
    public Job {
        Objects.requireNonNull(jobName, "jobName");
        Objects.requireNonNull(jobDisplayName, "jobDisplayName");
        Objects.requireNonNull(talents, "talents");
        Objects.requireNonNull(sources, "sources");
        items = List.copyOf(items);
        Set<Material> declaredItems = collectDeclaredItems(jobName, items);
        checkTalentItems(jobName, talents, declaredItems);
        checkSourceItems(jobName, sources, declaredItems);
        checkLootChanceTalents(jobName, talents, items);
        checkParents(jobName, talents);
        checkAllTalentsReachable(jobName, talents);
    }

    /**
     * Cherche un objet récoltable du métier.
     *
     * @param material l'objet
     * @return sa définition, ou vide si le métier ne le récolte pas
     */
    public Optional<JobItem> findItem(Material material) {
        return items.stream().filter(item -> item.material().equals(material)).findFirst();
    }

    private static Set<Material> collectDeclaredItems(JobName jobName, List<JobItem> items) {
        Set<Material> declaredItems = new HashSet<>();
        for (JobItem item : items) {
            if (!declaredItems.add(item.material())) {
                throw invalid(jobName, "objet " + item.material().value() + " déclaré deux fois");
            }
        }
        return declaredItems;
    }

    private static void checkTalentItems(JobName jobName, Talents talents, Set<Material> declaredItems) {
        for (Talent talent : talents.findAll()) {
            if (!declaredItems.contains(talent.item())) {
                throw invalid(jobName, "le talent " + talent.name().value() + " vise l'objet non déclaré "
                        + talent.item().value());
            }
        }
    }

    private static void checkSourceItems(JobName jobName, Sources sources, Set<Material> declaredItems) {
        sources.value().forEach((source, outputs) -> outputs.forEach(output -> {
            if (!declaredItems.contains(output)) {
                throw invalid(jobName, "la source " + source.material().value() + " donne l'objet non déclaré "
                        + output.value());
            }
        }));
    }

    /** Un objet sans talent {@link Bonus#LOOT_CHANCE} garderait une chance nulle : il ne tomberait jamais. */
    private static void checkLootChanceTalents(JobName jobName, Talents talents, List<JobItem> items) {
        for (JobItem item : items) {
            if (talents.findAllByItemAndBonus(item.material(), Bonus.LOOT_CHANCE).isEmpty()) {
                throw invalid(jobName, "l'objet " + item.material().value()
                        + " n'a aucun talent LOOT_CHANCE pour le débloquer");
            }
        }
    }

    private static void checkParents(JobName jobName, Talents talents) {
        for (Talent talent : talents.findAll()) {
            for (TalentName parent : talent.parents()) {
                if (talents.findByName(parent).isEmpty()) {
                    throw invalid(jobName, "le talent " + talent.name().value() + " a pour parent le talent inconnu "
                            + parent.value());
                }
            }
        }
    }

    /**
     * Vérifie que chaque talent peut devenir achetable. Un talent sans parent l'est toujours ; un autre le devient
     * dès qu'un de ses parents l'est. Des talents qui ne dépendent que les uns des autres, sans lien vers un talent
     * sans parent, ne pourraient jamais être achetés.
     */
    private static void checkAllTalentsReachable(JobName jobName, Talents talents) {
        Set<TalentName> reachable = new HashSet<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Talent talent : talents.findAll()) {
                if (!reachable.contains(talent.name()) && isReachable(talent, reachable)) {
                    reachable.add(talent.name());
                    changed = true;
                }
            }
        }
        List<String> unreachable = talents.findAll().stream()
                .map(Talent::name)
                .filter(talentName -> !reachable.contains(talentName))
                .map(TalentName::value)
                .sorted()
                .toList();
        if (!unreachable.isEmpty()) {
            throw invalid(jobName, "aucun talent sans parent ne mène aux talents " + unreachable);
        }
    }

    private static boolean isReachable(Talent talent, Set<TalentName> reachable) {
        return talent.parents().isEmpty() || talent.parents().stream().anyMatch(reachable::contains);
    }

    private static InvalidJobConfigurationException invalid(JobName jobName, String reason) {
        return new InvalidJobConfigurationException("Métier " + jobName.value() + " : " + reason);
    }

    /**
     * Nom d'un métier affiché aux joueurs.
     *
     * @param value le nom affiché, non vide
     */
    public record JobDisplayName(String value) {
        public JobDisplayName {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("Le nom affiché d'un métier ne peut pas être vide.");
            }
        }
    }
}
