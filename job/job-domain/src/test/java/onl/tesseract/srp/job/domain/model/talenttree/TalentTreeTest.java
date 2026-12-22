package onl.tesseract.srp.job.domain.model.talenttree;

import onl.tesseract.srp.job.domain.model.talent.TalentName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TalentTreeTest {

    private static final TalentName UNLOCK = new TalentName("UNLOCK");
    private static final TalentName QUALITY = new TalentName("QUALITY");
    private static final TalentName LOOT = new TalentName("LOOT");
    private static final CellType EMPTY = new EmptyCell();

    /**
     * Arbre de test, une lettre par case ; la rangée 0 est en bas :
     * <pre>
     * │   Q
     * A─U─┤
     *     L
     * </pre>
     */
    private static final TalentTree TREE = new TalentTree(new CellType[][]{
            {EMPTY, EMPTY, EMPTY, EMPTY, new SkillCell(LOOT)},
            {new RootCell(), ArrowType.Horizontal.toArrow(), new SkillCell(UNLOCK), ArrowType.Horizontal.toArrow(),
                    ArrowType.LeftT.toArrow()},
            {ArrowType.Vertical.toArrow(), EMPTY, EMPTY, EMPTY, new SkillCell(QUALITY)}
    });

    @Test
    void findRoot_givesRootPosition() {
        // when / then
        assertEquals(Optional.of(new CellPosition(1, 0)), TREE.findRoot());
    }

    @Test
    void findRoot_isEmptyWithoutRoot() {
        // given
        TalentTree tree = new TalentTree(new CellType[][]{{new SkillCell(UNLOCK)}});

        // when / then
        assertEquals(Optional.empty(), tree.findRoot());
    }

    @Test
    void findTalent_givesTalentPosition() {
        // when / then
        assertEquals(Optional.of(new CellPosition(2, 4)), TREE.findTalent(QUALITY));
    }

    @Test
    void findTalent_isEmptyWhenTalentIsNotDrawn() {
        // when / then
        assertEquals(Optional.empty(), TREE.findTalent(new TalentName("OTHER")));
    }

    @Test
    void findTalentsByBranch_stopsAtFirstTalent() {
        // when
        Map<Direction, List<TalentName>> talents = TREE.findTalentsByBranch().get(new CellPosition(1, 1));

        // then
        assertEquals(Map.of(Direction.RIGHT, List.of(UNLOCK)), talents);
    }

    @Test
    void findTalentsByBranch_givesTalentOfEachArmAtCrossing() {
        // when
        Map<Direction, List<TalentName>> talents = TREE.findTalentsByBranch().get(new CellPosition(1, 4));

        // then
        assertEquals(Map.of(Direction.UP, List.of(QUALITY), Direction.DOWN, List.of(LOOT)), talents);
    }

    @Test
    void findTalentsByBranch_gathersTalentsBeyondCrossing() {
        // when
        Map<Direction, List<TalentName>> talents = TREE.findTalentsByBranch().get(new CellPosition(1, 3));

        // then
        assertEquals(Map.of(Direction.RIGHT, List.of(QUALITY, LOOT)), talents);
    }

    @Test
    void findTalentsByBranch_isEmptyWhenArrowLeadsNowhere() {
        // when / then
        assertEquals(Map.of(), TREE.findTalentsByBranch().get(new CellPosition(2, 0)));
    }

    @Test
    void findTalentsByBranch_ignoresArrowNotLinkedToRoot() {
        // given
        TalentTree tree = new TalentTree(new CellType[][]{
                {new RootCell(), EMPTY, ArrowType.Horizontal.toArrow(), new SkillCell(UNLOCK)}});

        // when / then
        assertFalse(tree.findTalentsByBranch().containsKey(new CellPosition(0, 2)));
    }
}
