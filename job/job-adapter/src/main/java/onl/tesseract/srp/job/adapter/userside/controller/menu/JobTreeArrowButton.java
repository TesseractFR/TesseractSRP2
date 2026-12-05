package onl.tesseract.srp.job.adapter.userside.controller.menu;

import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.job.domain.model.talenttree.ArrowType;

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
}
