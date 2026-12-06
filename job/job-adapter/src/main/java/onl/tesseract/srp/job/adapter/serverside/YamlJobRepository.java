package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.*;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class YamlJobRepository implements JobRepository {

    private final static Path JOB_DIRECTORY = Path.of("plugins/Tesseract/job");
    private final static String FILE_EXT = ".yaml";

    private final Map<JobName, Job> jobs = new HashMap<>();

    @Override
    public List<Job> findAll() {
        if(jobs.isEmpty()){
            loadJobs();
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
        Job job = Job.builder()
                .jobName(new JobName(config.getString("name")))
                .jobDisplayName(new Job.JobDisplayName(config.getString("display-name")))
                .talents(loadTalents(config.getConfigurationSection("talents")))
                .sources(loadSources(config))
                .build()
                ;
        jobs.put(job.jobName(),job);
    }

    private Talents loadTalents(ConfigurationSection config){
        Talents talents = new Talents();
        for(String key : config.getKeys(false)){
            ConfigurationSection section = config.getConfigurationSection(key);
            if(section == null)continue;
            Talent talent = Talent.builder()
                    .name(new TalentName(key))
                    .maxLevel(new TalentLevel(section.getInt("maxLevel",1)))
                    .bonus(Bonus.valueOf(section.getString("bonus")))
                    .parents(section.getStringList("parents").stream().map(TalentName::new).collect(Collectors.toSet()))
                    .pricePerLevel(loadPricePerLevel(section))
                    .item(new Material(section.getString("item")))
                    .values(loadTalentBonusPerLevel(section))
                    .build();
            talents.add(talent.name(),talent);
        }
        return talents;
    }

    private Map<TalentLevel,TalentBonusValue> loadTalentBonusPerLevel(ConfigurationSection config){
        TalentLevel tmp = TalentLevel.ZERO;
        Map<TalentLevel,TalentBonusValue> outputMap = new HashMap<>();
        for(Double value : config.getDoubleList("values")){
            outputMap.put(tmp.next(),new TalentBonusValue(value));
            tmp = tmp.next();
        }
        return outputMap;
    }

    private Map<TalentLevel, TalentPoints> loadPricePerLevel(ConfigurationSection config){
        TalentLevel tmp = TalentLevel.ZERO;
        Map<TalentLevel,TalentPoints> outputMap = new HashMap<>();
        for(Integer price : config.getIntegerList("prices")){
            outputMap.put(tmp.next(),new TalentPoints(price));
            tmp = tmp.next();
        }
        return outputMap;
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
