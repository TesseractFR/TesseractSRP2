package onl.tesseract.srp.job.adapter.serverside;

import lombok.extern.slf4j.Slf4j;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobItem;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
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
    private static final long DEFAULT_EXPERIENCE_PER_LEVEL = 100;
    private static final int DEFAULT_MAX_LEVEL = 50;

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
            JobName jobName = new JobName(config.getString("name"));
            Job job = new Job(
                    jobName,
                    new Job.JobDisplayName(config.getString("display-name")),
                    loadProgression(config),
                    loadItems(config.getConfigurationSection("items")),
                    loadTalents(config.getConfigurationSection("talents")),
                    loadSources(config));
            jobs.put(job.jobName(), job);
        } catch (InvalidJobConfigurationException | IllegalArgumentException exception) {
            log.error("Métier non chargé, configuration invalide dans {} : {}", path, exception.getMessage());
        }
    }

    private JobProgressionCurve loadProgression(ConfigurationSection config) {
        return new JobProgressionCurve(
                new JobExperience(config.getLong("progression.xp-per-level", DEFAULT_EXPERIENCE_PER_LEVEL)),
                new JobLevel(config.getInt("progression.max-level", DEFAULT_MAX_LEVEL)));
    }

    private List<JobItem> loadItems(ConfigurationSection config) {
        if (config == null) {
            return List.of();
        }
        List<JobItem> items = new ArrayList<>();
        for (String key : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(key);
            if (section == null) continue;
            items.add(new JobItem(
                    new Material(key),
                    section.getDouble("base-chance"),
                    section.getDouble("base-quality"),
                    new JobExperience(section.getLong("xp"))));
        }
        return items;
    }

    private Talents loadTalents(ConfigurationSection config){
        if (config == null) {
            return Talents.of(List.of());
        }
        List<Talent> talents = new ArrayList<>();
        for(String key : config.getKeys(false)){
            ConfigurationSection section = config.getConfigurationSection(key);
            if(section == null)continue;
            talents.add(new Talent(
                    new TalentName(key),
                    getBonus(section),
                    new Material(section.getString("item")),
                    section.getInt("maxLevel", 1),
                    section.getIntegerList("prices").stream().map(TalentPoints::new).toList(),
                    section.getDoubleList("values"),
                    section.getStringList("parents").stream().map(TalentName::new).collect(Collectors.toSet())));
        }
        return Talents.of(talents);
    }

    private static Bonus getBonus(ConfigurationSection talentSection) {
        return Optional.ofNullable(talentSection.getString("bonus"))
                .map(Bonus::valueOf)
                .orElseThrow(() -> new InvalidJobConfigurationException(
                        "Champ manquant : " + talentSection.getCurrentPath() + ".bonus"));
    }

    private Sources loadSources(ConfigurationSection config){
        if(config == null) {
            return new Sources(new HashMap<>());
        }
        Map<Source, List<Material>> sources = new HashMap<>();
        ConfigurationSection breakConf = config.getConfigurationSection("break");
        if(breakConf != null){
            for(String key : breakConf.getKeys(false)){
                sources.put(new Source(new Material(key), SourceType.BLOCK), breakConf.getStringList(key).stream().map(Material::new).collect(Collectors.toList()));
            }
        }

        return new Sources(sources);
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
