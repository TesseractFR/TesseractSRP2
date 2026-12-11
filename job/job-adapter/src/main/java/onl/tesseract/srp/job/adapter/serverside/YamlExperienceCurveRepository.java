package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.job.domain.model.progression.ExperienceCurve;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.port.serverside.ExperienceCurveRepository;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lit la courbe d'XP commune aux métiers dans {@code plugins/Tesseract/job-levels.yml}.
 * <p>
 * Le fichier liste l'XP à accumuler pour passer chaque niveau, à partir du niveau 1 :
 * <pre>
 * levels: [100, 250, 500]
 * </pre>
 * Le fichier est hors du dossier {@code job/}, dont chaque {@code .yaml} est lu comme un métier.
 * La courbe est lue au premier besoin puis gardée en mémoire.
 */
@Component
public class YamlExperienceCurveRepository implements ExperienceCurveRepository {

    private static final Path CURVE_FILE = Path.of("plugins/Tesseract/job-levels.yml");

    private ExperienceCurve experienceCurve;

    @Override
    public ExperienceCurve getExperienceCurve() {
        if (experienceCurve == null) {
            experienceCurve = loadExperienceCurve();
        }
        return experienceCurve;
    }

    private ExperienceCurve loadExperienceCurve() {
        if (!Files.isRegularFile(CURVE_FILE)) {
            throw new IllegalStateException("Courbe d'XP des métiers introuvable : " + CURVE_FILE);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(CURVE_FILE.toFile());
        return new ExperienceCurve(config.getIntegerList("levels").stream()
                .map(XPAmount::new)
                .toList());
    }
}
