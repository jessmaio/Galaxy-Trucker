package it.polimi.ingsw.psp52.model;

public enum Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT;

    public Direction getOpposite() {
        return switch (this) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    public Direction getRotated(Direction verse) {
        switch (verse) {
            case LEFT -> {
                return switch (this) {
                    case UP -> LEFT;
                    case DOWN -> RIGHT;
                    case LEFT -> DOWN;
                    case RIGHT -> UP;
                };
            }
            case RIGHT -> {
                return switch (this) {
                    case UP -> RIGHT;
                    case DOWN -> LEFT;
                    case LEFT -> UP;
                    case RIGHT -> DOWN;
                };
            }
            default -> {
                return this;
            }
        }
    }
}
