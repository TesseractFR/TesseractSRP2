package onl.tesseract.srp.job.adapter.userside.controller.menu;

import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.domain.model.ItemTag;
import onl.tesseract.srp.job.domain.model.talenttree.ArrowType;
import onl.tesseract.srp.job.domain.model.talenttree.Direction;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Item ItemsAdder qui dessine chaque type de flèche de l'arbre de talents.
 * <p>
 * Cette classe vit dans l'adapter parce que le rendu Bukkit est un détail technique
 * que le domaine ne doit pas connaître.
 */
public final class JobTreeArrowButton {

    private JobTreeArrowButton() {
    }

    /**
     * Donne le bouton de menu qui représente un type de flèche.
     *
     * @param arrowType le type de flèche
     * @return le bouton ItemsAdder affiché dans la case
     */
    public static CustomMenuButton of(ArrowType arrowType) {
        return switch (arrowType) {
            case TopRight -> CustomMenuButton.JOB_TREE_ARROW_TOP_RIGHT;
            case TopLeft -> CustomMenuButton.JOB_TREE_ARROW_TOP_LEFT;
            case Horizontal -> CustomMenuButton.JOB_TREE_ARROW_HORIZONTAL;
            case Vertical -> CustomMenuButton.JOB_TREE_ARROW_VERTICAL;
            case T -> CustomMenuButton.JOB_TREE_ARROW_T;
            case Cross -> CustomMenuButton.JOB_TREE_ARROW_CROSS;
            case ReversedT -> CustomMenuButton.JOB_TREE_ARROW_REVERSED_T;
            case RightT -> CustomMenuButton.JOB_TREE_ARROW_RIGHT_T;
            case LeftT -> CustomMenuButton.JOB_TREE_ARROW_LEFT_T;
        };
    }

    /** Une flèche dorée garde un bras émeraude vers chaque talent accessible pas encore acheté. */
    public static ItemTag of(ArrowType arrowType, Map<Direction, BranchDisplayState> branchStates) {
        return new ItemTag(of(arrowType).getItemTag().value() + colorSuffix(arrowType, branchStates));
    }

    private static String colorSuffix(ArrowType arrowType, Map<Direction, BranchDisplayState> branchStates) {
        Collection<BranchDisplayState> states = branchStates.values();
        if (!states.contains(BranchDisplayState.BOUGHT)) {
            return states.contains(BranchDisplayState.ACCESSIBLE) ? "_accessible" : "_locked";
        }
        if (!states.contains(BranchDisplayState.ACCESSIBLE)) {
            return "";
        }
        return Arrays.stream(Direction.values())
                .filter(arrowType::isOpenTo)
                .filter(direction -> branchStates.get(direction) != BranchDisplayState.ACCESSIBLE)
                .map(direction -> direction.name().toLowerCase())
                .collect(Collectors.joining("_", "_bought_", ""));
    }
}
