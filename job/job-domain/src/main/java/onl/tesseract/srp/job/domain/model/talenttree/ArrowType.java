package onl.tesseract.srp.job.domain.model.talenttree;

import java.util.Set;

public enum ArrowType {
    TopRight(Direction.UP, Direction.RIGHT),
    TopLeft(Direction.UP, Direction.LEFT),
    Horizontal(Direction.LEFT, Direction.RIGHT),
    Vertical(Direction.UP, Direction.DOWN),
    T(Direction.LEFT, Direction.RIGHT, Direction.DOWN),
    Cross(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
    ReversedT(Direction.LEFT, Direction.RIGHT, Direction.UP),
    RightT(Direction.UP, Direction.DOWN, Direction.RIGHT),
    LeftT(Direction.UP, Direction.DOWN, Direction.LEFT);

    private final Set<Direction> directions;

    ArrowType(Direction... directions) {
        this.directions = Set.of(directions);
    }

    public boolean isOpenTo(Direction direction) {
        return directions.contains(direction);
    }

    public Arrow toArrow(){
        return new Arrow(this);
    }
}
