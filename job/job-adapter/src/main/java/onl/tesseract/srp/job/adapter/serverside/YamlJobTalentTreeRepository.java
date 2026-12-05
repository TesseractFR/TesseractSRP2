package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talenttree.*;
import onl.tesseract.srp.job.domain.port.serverside.JobTalentTreeRepository;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Lit l'arbre de talents d'un métier dans {@code plugins/Tesseract/job/<métier>.skills}. Chaque arbre est lu une
 * seule fois, puis gardé en mémoire jusqu'à l'arrêt du serveur : pas de rechargement à chaud (D11).
 */
@Component
public class YamlJobTalentTreeRepository implements JobTalentTreeRepository {

    private static final Path JOB_DIRECTORY = Path.of("plugins/Tesseract/job");
    private static final String FILE_EXTENSION = ".skills";

    private final Map<JobName, TalentTree> talentTrees = new ConcurrentHashMap<>();

    @Override
    public Optional<TalentTree> findTalentTree(JobName jobName) {
        return Optional.ofNullable(talentTrees.get(jobName))
                .or(() -> readTalentTree(jobName));
    }

    private Optional<TalentTree> readTalentTree(JobName jobName) {
        Path file = JOB_DIRECTORY.resolve(jobName.value() + FILE_EXTENSION);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        TalentTree talentTree = parseTalentTree(file, readLines(file));
        talentTrees.put(jobName, talentTree);
        return Optional.of(talentTree);
    }

    private static List<String> readLines(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException exception) {
            throw new UncheckedIOException("Lecture impossible de l'arbre de talents " + file, exception);
        }
    }

    private TalentTree parseTalentTree(Path file, List<String> lines) {
        List<String> content = lines.stream()
                .map(l->l.replace("\r","")
                        .replace("\n",""))
                .toList();
        List<String> graph = content.stream()
                .filter(it-> !it.contains("="))
                .takeWhile(line -> !line.equals("END"))
                .toList().reversed();

        Map<Character, TalentName> talentNameMap = content.stream()
                .takeWhile(line -> !line.startsWith("="))
                .map(line -> parseSymbolLine(file, line))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (first, _) -> {
                    throw new InvalidJobConfigurationException(
                            "Symbole associé à deux talents dans " + file + ", dont " + first.value());
                }));

        return new TalentTree(parseGraphToGrid(graph, talentNameMap));
    }

    private static Map.Entry<Character, TalentName> parseSymbolLine(Path file, String line) {
        String[] parts = line.split("=", 2);
        if (parts.length != 2 || parts[0].length() != 1 || parts[1].isBlank()) {
            throw new InvalidJobConfigurationException(
                    "Ligne attendue sous la forme caractère=talent dans " + file + " : " + line);
        }
        return Map.entry(parts[0].charAt(0), new TalentName(parts[1]));
    }

    private CellType[][] parseGraphToGrid(List<String> graphLines, Map<Character, TalentName> talentNameMap) {
        if (graphLines.isEmpty()) {
            return new CellType[0][0];
        }

        int height = graphLines.size();
        int width = graphLines.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        CellType[][] grid = new CellType[height][width];

        for (int y = 0; y < height; y++) {
            String line = graphLines.get(y);
            for (int x = 0; x < width; x++) {
                if (x < line.length()) {
                    char symbol = line.charAt(x);
                    grid[y][x] = findCellBySymbol(symbol).orElseGet(() -> toTalentCell(symbol, talentNameMap));
                } else {
                    grid[y][x] = new EmptyCell();
                }
            }
        }

        return grid;
    }

    private CellType toTalentCell(char symbol, Map<Character, TalentName> talentNameMap) {
        return Optional.ofNullable(talentNameMap.get(symbol))
                .<CellType>map(talentName -> talentName.value().equals("ROOT")
                        ? new RootCell()
                        : new SkillCell(talentName))
                .orElseGet(EmptyCell::new);
    }

    private Optional<CellType> findCellBySymbol(char symbol) {
        return switch (symbol) {
            case ' ' -> Optional.of(new EmptyCell());
            case '└' -> Optional.of(ArrowType.TopRight.toArrow());
            case '┘' -> Optional.of(ArrowType.TopLeft.toArrow());
            case '─' -> Optional.of(ArrowType.Horizontal.toArrow());
            case '│' -> Optional.of(ArrowType.Vertical.toArrow());
            case '┬' -> Optional.of(ArrowType.T.toArrow());
            case '┼' -> Optional.of(ArrowType.Cross.toArrow());
            case '┴' -> Optional.of(ArrowType.ReversedT.toArrow());
            case '├' -> Optional.of(ArrowType.RightT.toArrow());
            case '┤' -> Optional.of(ArrowType.LeftT.toArrow());
            default -> Optional.empty();
        };
    }
}
