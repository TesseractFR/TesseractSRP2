package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Products;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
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

/**
 * Lit la définition des métiers dans les fichiers {@code plugins/Tesseract/job/*.yaml}.
 * <p>
 * Chaque item récolté est déclaré dans la section {@code items}, avec son XP et ses sources rangées par type :
 * <pre>
 * items:
 *   TITANE:
 *     xp: 5
 *     sources:
 *       BLOCK: [IRON_ORE, DEEPSLATE_IRON_ORE]
 * </pre>
 * Les talents désignent leur item par son nom, qui doit être déclaré dans {@code items}.
 */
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
        ConfigurationSection itemsConfig = config.getConfigurationSection("items");
        Products products = loadProducts(itemsConfig);
        Job job = Job.builder()
                .jobName(new JobName(config.getString("name")))
                .jobDisplayName(new Job.JobDisplayName(config.getString("display-name")))
                .icon(new MaterialName(config.getString("icon")))
                .talents(loadTalents(config.getConfigurationSection("talents"), products))
                .sources(loadSources(itemsConfig, products))
                .products(products)
                .build()
                ;
        jobs.put(job.jobName(),job);
    }

    private Products loadProducts(ConfigurationSection itemsConfig){
        Set<Material> materials = new HashSet<>();
        if(itemsConfig != null){
            for(String itemName : itemsConfig.getKeys(false)){
                materials.add(new Material(itemName, new XPAmount(itemsConfig.getInt(itemName + ".xp", 0))));
            }
        }
        return new Products(materials);
    }

    private Talents loadTalents(ConfigurationSection config, Products products){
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
                    .item(findItem(products, section.getString("item"), key))
                    .values(loadTalentBonusPerLevel(section))
                    .build();
            talents.add(talent.name(),talent);
        }
        return talents;
    }

    private Material findItem(Products products, String itemName, String talentName){
        return products.findByName(itemName)
                .orElseThrow(() -> new IllegalArgumentException("Le talent " + talentName
                        + " désigne l'item " + itemName + ", absent de la section items"));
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

    /**
     * Construit l'index source → items à partir des sources déclarées par chaque item.
     */
    private Sources loadSources(ConfigurationSection itemsConfig, Products products){
        Map<Source, List<Material>> sources = new LinkedHashMap<>();
        if(itemsConfig == null) {
            return new Sources(sources);
        }
        for(Material material : products.materials()){
            ConfigurationSection sourcesConfig = itemsConfig.getConfigurationSection(material.value() + ".sources");
            if(sourcesConfig == null) continue;
            for(String sourceType : sourcesConfig.getKeys(false)){
                SourceType type = SourceType.valueOf(sourceType);
                for(String sourceName : sourcesConfig.getStringList(sourceType)){
                    sources.computeIfAbsent(new Source(new SourceName(sourceName), type), source -> new ArrayList<>())
                            .add(material);
                }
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
