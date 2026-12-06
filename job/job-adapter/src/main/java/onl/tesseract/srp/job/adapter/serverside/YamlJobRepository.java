package onl.tesseract.srp.job.adapter.serverside;

import lombok.extern.slf4j.Slf4j;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobItem;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Component
public class YamlJobRepository implements JobRepository {

    private final static Path JOB_DIRECTORY = Path.of("plugins/Tesseract/job");
    private final static String FILE_EXT = ".yaml";

    private final Map<JobName, Job> jobs = new HashMap<>();
    private boolean loaded;

    @Override
    public List<Job> findAll() {
        if (!loaded) {
            loadJobs();
            loaded = true;
        }
        return List.copyOf(jobs.values());
    }

    private void loadJobs(){
        for (Path path : loadFiles()){
            loadJob(path);
        }
    }

    private void loadJob(Path path){
        YamlConfiguration config =  YamlConfiguration.loadConfiguration(path.toFile());
        try {
            Job job = new Job(
                    new JobName(getRequiredString(config, "name")),
                    new Job.JobDisplayName(getRequiredString(config, "display-name")),
                    loadItems(config),
                    loadTalents(config),
                    loadSources(config));
            jobs.put(job.jobName(), job);
        } catch (InvalidJobConfigurationException | IllegalArgumentException exception) {
            log.error("Métier non chargé, configuration invalide dans {} : {}", path, exception.getMessage());
        }
    }

    private List<JobItem> loadItems(ConfigurationSection config) {
        return findAllSubsections(config, "items").stream()
                .map(section -> new JobItem(
                        new Material(section.getName()),
                        getRequiredExperience(section)))
                .toList();
    }

    private Talents loadTalents(ConfigurationSection config) {
        return Talents.of(findAllSubsections(config, "talents").stream()
                .map(section -> new Talent(
                        new TalentName(section.getName()),
                        Bonus.valueOf(getRequiredString(section, "bonus")),
                        new Material(getRequiredString(section, "item")),
                        section.getInt("maxLevel", 1),
                        section.getIntegerList("prices").stream().map(TalentPoints::new).toList(),
                        section.getDoubleList("values"),
                        findAllStrings(section, "parents").stream().map(TalentName::new).collect(Collectors.toSet())))
                .toList());
    }

    private Sources loadSources(ConfigurationSection config) {
        Map<Source, List<Material>> sources = new HashMap<>();
        Optional.ofNullable(config.getConfigurationSection("break")).ifPresent(breakSection ->
                breakSection.getKeys(false).forEach(key -> sources.put(
                        new Source(new Material(key), SourceType.BLOCK),
                        findAllStrings(breakSection, key).stream().map(Material::new).toList())));
        return new Sources(sources);
    }

    /**
     * Liste les sous-sections d'une section, vide si la section est absente.
     *
     * @throws InvalidJobConfigurationException si une entrée n'est pas une section (par exemple {@code TITANE: 5})
     */
    private static List<ConfigurationSection> findAllSubsections(ConfigurationSection config, String key) {
        return Optional.ofNullable(config.getConfigurationSection(key))
                .map(section -> section.getKeys(false).stream()
                        .map(childKey -> Optional.ofNullable(section.getConfigurationSection(childKey))
                                .orElseThrow(() -> new InvalidJobConfigurationException(
                                        "Entrée qui n'est pas une section : " + pathOf(section, childKey))))
                        .toList())
                .orElse(List.of());
    }

    /**
     * Lit une liste de textes, vide si la clé est absente.
     *
     * @throws InvalidJobConfigurationException si la clé existe sans être une liste (par exemple {@code parents: X}
     *                                          au lieu de {@code parents: [X]}), pour ne pas perdre la valeur
     */
    private static List<String> findAllStrings(ConfigurationSection section, String key) {
        if (section.contains(key) && !section.isList(key)) {
            throw new InvalidJobConfigurationException("Liste attendue : " + pathOf(section, key));
        }
        return section.getStringList(key);
    }

    private static String getRequiredString(ConfigurationSection section, String key) {
        return Optional.ofNullable(section.getString(key))
                .orElseThrow(() -> new InvalidJobConfigurationException("Champ manquant : " + pathOf(section, key)));
    }

    /** Lit l'expérience que rapporte un objet : le champ {@code xp}, entier et obligatoire. */
    private static JobExperience getRequiredExperience(ConfigurationSection itemSection) {
        if (!itemSection.isInt("xp") && !itemSection.isLong("xp")) {
            throw new InvalidJobConfigurationException("Champ manquant ou non entier : " + pathOf(itemSection, "xp"));
        }
        return new JobExperience(itemSection.getLong("xp"));
    }

    private static String pathOf(ConfigurationSection section, String key) {
        return Optional.ofNullable(section.getCurrentPath())
                .filter(path -> !path.isEmpty())
                .map(path -> path + "." + key)
                .orElse(key);
    }

    private List<Path> loadFiles(){
        if(!Files.exists(JOB_DIRECTORY) || !Files.isDirectory(JOB_DIRECTORY))return new ArrayList<>();

        try(Stream<Path> paths = Files.list(JOB_DIRECTORY)) {
             return paths.filter(path -> path.toString().endsWith(FILE_EXT))
                    .collect(Collectors.toList());
        } catch (IOException exception) {
            throw new UncheckedIOException("Lecture impossible du dossier des métiers " + JOB_DIRECTORY, exception);
        }

    }
}
