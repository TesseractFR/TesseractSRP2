package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

import java.util.Objects;

/**
 * Objet récoltable par un métier.
 *
 * @param material    l'objet
 * @param baseChance  chance d'obtenir l'objet sans talent, entre 0 et 1
 * @param baseQuality chance de monter la qualité de l'objet sans talent, entre 0 et 1
 * @param experience  expérience de métier gagnée en obtenant l'objet, avant bonus
 */
public record JobItem(Material material, double baseChance, double baseQuality, JobExperience experience) {

    /**
     * @throws InvalidJobConfigurationException si une chance sort de l'intervalle [0, 1]
     */
    public JobItem {
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(experience, "experience");
        if (isOutsideProbabilityRange(baseChance)) {
            throw new InvalidJobConfigurationException(
                    "Objet " + material.value() + " : chance de base hors de [0, 1] (" + baseChance + ")");
        }
        if (isOutsideProbabilityRange(baseQuality)) {
            throw new InvalidJobConfigurationException(
                    "Objet " + material.value() + " : chance de qualité de base hors de [0, 1] (" + baseQuality + ")");
        }
    }

    private static boolean isOutsideProbabilityRange(double value) {
        return value < 0 || value > 1;
    }
}
