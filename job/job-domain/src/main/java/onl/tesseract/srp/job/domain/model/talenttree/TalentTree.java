package onl.tesseract.srp.job.domain.model.talenttree;

import onl.tesseract.srp.job.domain.model.talent.TalentName;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record TalentTree(
        CellType[][] matrix
) {

    public Optional<CellPosition> findRoot() {
        return findCell(new RootCell());
    }

    public Optional<CellPosition> findTalent(TalentName talentName) {
        return findCell(new SkillCell(talentName));
    }

    private Optional<CellPosition> findCell(CellType cell) {
        for (int row = 0; row < matrix.length; row++) {
            for (int column = 0; column < matrix[row].length; column++) {
                if (matrix[row][column].equals(cell)) {
                    return Optional.of(new CellPosition(row, column));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Donne, pour chaque case reliée à la racine, les premiers talents rencontrés dans chaque direction
     * en s'éloignant de la racine.
     */
    public Map<CellPosition, Map<Direction, List<TalentName>>> findTalentsByBranch() {
        Map<CellPosition, Map<Direction, List<TalentName>>> talentsByBranch = new HashMap<>();
        findRoot().ifPresent(root -> explore(root, talentsByBranch));
        return talentsByBranch;
    }

    private List<TalentName> explore(CellPosition position,
                                     Map<CellPosition, Map<Direction, List<TalentName>>> talentsByBranch) {
        // Une case déjà vue ramène vers la racine
        if (talentsByBranch.containsKey(position)) {
            return List.of();
        }
        Map<Direction, List<TalentName>> branches = new EnumMap<>(Direction.class);
        talentsByBranch.put(position, branches);
        for (Direction direction : Direction.values()) {
            CellPosition next = direction.next(position);
            if (isOpenTo(position, direction) && isOpenTo(next, direction.opposite())) {
                List<TalentName> talents = explore(next, talentsByBranch);
                if (!talents.isEmpty()) {
                    branches.put(direction, talents);
                }
            }
        }
        return cellAt(position) instanceof SkillCell skillCell
                ? List.of(skillCell.talent())
                : branches.values().stream().flatMap(List::stream).toList();
    }

    private boolean isOpenTo(CellPosition position, Direction direction) {
        return switch (cellAt(position)) {
            case Arrow arrow -> arrow.type().isOpenTo(direction);
            case RootCell ignored -> true;
            case SkillCell ignored -> true;
            case EmptyCell ignored -> false;
        };
    }

    private CellType cellAt(CellPosition position) {
        boolean inside = position.row() >= 0 && position.row() < matrix.length
                && position.column() >= 0 && position.column() < matrix[position.row()].length;
        return inside ? matrix[position.row()][position.column()] : new EmptyCell();
    }
}
