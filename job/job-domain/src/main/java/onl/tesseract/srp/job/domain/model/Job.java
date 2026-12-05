package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.Talents;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Définition d'un métier : sa progression, les objets qu'il récolte, ses talents et les sources qu'il exploite.
 *
 * @param jobName        nom technique du métier
 * @param jobDisplayName nom affiché aux joueurs
 * @param progression    courbe de niveaux du métier
 * @param items          objets récoltables, chacun déclaré une seule fois
 * @param talents        talents de l'arbre du métier
 * @param sources        sources exploitées et objets qu'elles peuvent donner
 */
public record Job(
        JobName jobName,
        JobDisplayName jobDisplayName,
        JobProgressionCurve progression,
        List<JobItem> items,
        Talents talents,
        Sources sources
) {

    /**
     * @throws InvalidJobConfigurationException si un objet est déclaré deux fois, si un talent ou une source vise
     *                                          un objet non déclaré, si un objet a plusieurs talents
     *                                          {@link Bonus#UNLOCK}, si un talent a un parent inconnu, ou si les
     *                                          prérequis forment un cycle
     */
    public Job {
        Objects.requireNonNull(jobName, "jobName");
        Objects.requireNonNull(jobDisplayName, "jobDisplayName");
        Objects.requireNonNull(progression, "progression");
        Objects.requireNonNull(talents, "talents");
        Objects.requireNonNull(sources, "sources");
        items = List.copyOf(items);
        Set<Material> declaredItems = collectDeclaredItems(jobName, items);
        checkTalentItems(jobName, talents, declaredItems);
        checkSourceItems(jobName, sources, declaredItems);
        checkUnlockTalents(jobName, talents, declaredItems);
        checkParents(jobName, talents);
        checkNoCycle(jobName, talents);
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

    private static void checkUnlockTalents(JobName jobName, Talents talents, Set<Material> declaredItems) {
        for (Material item : declaredItems) {
            List<Talent> unlockTalents = talents.findAllByItemAndBonus(item, Bonus.UNLOCK);
            if (unlockTalents.size() > 1) {
                throw invalid(jobName, "l'objet " + item.value() + " a plusieurs talents UNLOCK "
                        + unlockTalents.stream().map(talent -> talent.name().value()).sorted().toList());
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
     * Vérifie par un parcours en profondeur qu'aucun talent n'est, directement ou non, son propre prérequis :
     * un tel talent ne pourrait jamais être acheté.
     */
    private static void checkNoCycle(JobName jobName, Talents talents) {
        Set<TalentName> checked = new HashSet<>();
        for (Talent talent : talents.findAll()) {
            visitParents(jobName, talents, talent, new ArrayList<>(), checked);
        }
    }

    private static void visitParents(JobName jobName, Talents talents, Talent talent,
                                     List<TalentName> path, Set<TalentName> checked) {
        if (checked.contains(talent.name())) {
            return;
        }
        if (path.contains(talent.name())) {
            throw invalid(jobName, "les prérequis forment un cycle entre les talents "
                    + path.subList(path.indexOf(talent.name()), path.size()).stream()
                    .map(TalentName::value)
                    .collect(Collectors.joining(", ")));
        }
        path.add(talent.name());
        for (TalentName parent : talent.parents()) {
            talents.findByName(parent).ifPresent(parentTalent -> visitParents(jobName, talents, parentTalent, path, checked));
        }
        path.removeLast();
        checked.add(talent.name());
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
