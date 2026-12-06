package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.port.serverside.JobProgressionCurveRepository;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Lit la courbe de progression commune à tous les métiers dans {@code plugins/Tesseract/job-progression.yaml} :
 * {@code max-level}, puis sous {@code experience-to-reach} l'expérience à accumuler pour atteindre chaque niveau,
 * de 2 au niveau maximal. Le fichier est hors du dossier {@code job/}, dont chaque {@code *.yaml} est un métier.
 * <p>
 * La courbe est lue au premier besoin puis gardée en cache, sans rechargement à chaud. Une lecture qui échoue
 * sera retentée au prochain appel.
 */
@Component
public class YamlJobProgressionCurveRepository implements JobProgressionCurveRepository {

    private static final Path CURVE_FILE = Path.of("plugins/Tesseract/job-progression.yaml");
    private static final String MAX_LEVEL_KEY = "max-level";
    private static final String EXPERIENCE_KEY = "experience-to-reach";

    private JobProgressionCurve curve;

    @Override
    public JobProgressionCurve getCurve() {
        if (curve == null) {
            curve = loadCurve();
        }
        return curve;
    }

    private static JobProgressionCurve loadCurve() {
        if (!Files.isRegularFile(CURVE_FILE)) {
            throw invalid("fichier introuvable");
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(CURVE_FILE.toFile());
        if (!config.isInt(MAX_LEVEL_KEY)) {
            throw invalid("champ " + MAX_LEVEL_KEY + " absent ou non entier");
        }
        Map<JobLevel, JobExperience> experienceToReach = loadExperienceToReach(config);
        try {
            return new JobProgressionCurve(new JobLevel(config.getInt(MAX_LEVEL_KEY)), experienceToReach);
        } catch (InvalidJobConfigurationException | IllegalArgumentException exception) {
            throw invalid(exception.getMessage());
        }
    }

    private static Map<JobLevel, JobExperience> loadExperienceToReach(ConfigurationSection config) {
        ConfigurationSection section = Optional.ofNullable(config.getConfigurationSection(EXPERIENCE_KEY))
                .orElseThrow(() -> invalid("section " + EXPERIENCE_KEY + " absente"));
        Map<JobLevel, JobExperience> experienceToReach = new HashMap<>();
        for (String key : section.getKeys(false)) {
            if (!section.isInt(key) && !section.isLong(key)) {
                throw invalid(EXPERIENCE_KEY + "." + key + " n'est pas un nombre entier");
            }
            try {
                experienceToReach.put(new JobLevel(Integer.parseInt(key)), new JobExperience(section.getLong(key)));
            } catch (IllegalArgumentException exception) {
                throw invalid(EXPERIENCE_KEY + "." + key + " refusé (" + exception.getMessage() + ")");
            }
        }
        return experienceToReach;
    }

    private static InvalidJobConfigurationException invalid(String reason) {
        return new InvalidJobConfigurationException("Courbe de progression non chargée, " + CURVE_FILE + " : " + reason);
    }
}
