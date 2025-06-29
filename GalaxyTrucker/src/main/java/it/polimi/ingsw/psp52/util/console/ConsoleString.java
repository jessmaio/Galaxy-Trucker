package it.polimi.ingsw.psp52.util.console;

public class ConsoleString {
    private String str;
    private ConsoleColor color;

    public ConsoleString(String str, ConsoleColor color) {
        this.str = str;
        this.color = color;
    }

    public String str() {
        return str;
    }

    public void str(String str) {
        this.str = str;
    }

    public ConsoleColor color() {
        return color;
    }

    public void color(ConsoleColor color) {
        this.color = color;
    }

    public ConsoleString copy() {
        return new ConsoleString(str, color);
    }
}
