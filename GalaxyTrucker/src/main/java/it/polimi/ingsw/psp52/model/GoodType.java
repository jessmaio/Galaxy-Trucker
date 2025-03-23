package it.polimi.ingsw.psp52.model;

/*public enum GoodType {
    ANY,
    BLUE,
    GREEN,
    YELLOW,
    RED,
}*/

public enum GoodType {
    RED(0),
    YELLOW(1),
    GREEN(2),
    BLUE(3),
    ANY(4);

    private final int priority;

    GoodType(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}
