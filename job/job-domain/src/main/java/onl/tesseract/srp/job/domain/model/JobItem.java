package onl.tesseract.srp.job.domain.model;

import java.util.Objects;

/**
 * Objet récoltable par un métier. Sa chance d'être obtenu et sa qualité dépendent des talents du joueur.
 *
 * @param material   l'objet
 * @param experience expérience de métier gagnée en obtenant l'objet, avant bonus
 */
public record JobItem(Material material, JobExperience experience) {

    public JobItem {
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(experience, "experience");
    }
}
