package it.polimi.ingsw.psp52.util.console;

import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUtils {
    private final static String OS_NAME = System.getProperty("os.name").toLowerCase();

    private final static PrintWriter writer;

    private static final char escCode = 0x1B;
    public static final String COLOR_RESET = String.format("%c[0m", escCode);

    private static int width;
    private static int height;

    private static ConsoleColor currentColor;
    private static ConsoleColor savedColor;

    static {
        /*
        Windows only works with console
        macOS only works with standard System.out
        Linux works both ways (console is better since it really clears the screen)
         */
        Console console = System.console();
        if (OS_NAME.contains("mac") || console == null) {
            writer = new PrintWriter(new OutputStreamWriter(System.out), true);
        }
        else {
            writer = console.writer();
        }
    }

    public static int getWidth() {
        return width;
    }

    public static int getHeight() {
        return height;
    }

    public synchronized static void clearScreen() {
        writer.printf("%c[2J", escCode);
        flush();
    }

    public synchronized static void clearScreen(int option) {
        writer.printf("%c[%dJ", escCode, Math.max(0, Math.min(3, option)));
        flush();
    }

    public synchronized static void clearLine() {
        writer.printf("%c[2K", escCode);
        flush();
    }

    public synchronized static void moveCursorTo(int row, int column) {
        writer.printf("%c[%d;%df", escCode, row, column);
    }

    public synchronized static void saveCursorPosition() {
        if (OS_NAME.contains("mac")) {
            writer.printf("%c7", escCode);
        }
        else {
            writer.printf("%c[s", escCode);
        }
    }

    public synchronized static void restoreCursorPosition() {
        if (OS_NAME.contains("mac")) {
            writer.printf("%c8", escCode);
        }
        else {
            writer.printf("%c[u", escCode);
        }
    }

    public synchronized static void setColor(ConsoleColor color) {
        writer.printf(String.format("%c[38;5;%dm", escCode, color.ordinal()));
        currentColor = color;
    }

    public synchronized static void saveColor() {
        savedColor = currentColor;
    }

    public synchronized static void restoreColor() {
        setColor(savedColor);
    }

    public synchronized static void setBgColor(ConsoleColor color) {
        writer.printf(String.format("%c[48;5;%dm", escCode, color.ordinal()));
    }

    public synchronized static void highlight() {
        writer.printf(String.format("%c[7m", escCode));
    }

    public synchronized static void print(ConsoleString consoleString) {
        writer.printf(String.format("%c[38;5;%dm", escCode, consoleString.color().ordinal()) + consoleString.str());
        currentColor = consoleString.color();
        flush();
    }

    public synchronized static void print(String string) {
        writer.printf(COLOR_RESET + string);
        flush();
    }

    public synchronized static void printTo(ConsoleString consoleString, int row, int column) {
        moveCursorTo(row, column);
        print(consoleString);
    }

    public synchronized static void printTo(String string, int row, int column) {
        moveCursorTo(row, column);
        print(string);
    }

    public synchronized static void printToAndRestore(ConsoleString consoleString, int row, int column) {
        saveCursorPosition();
        saveColor();
        printTo(consoleString, row, column);
        restoreCursorPosition();
        restoreColor();
    }

    public synchronized static void printToAndRestore(String string, int row, int column) {
        saveCursorPosition();
        saveColor();
        printTo(string, row, column);
        restoreCursorPosition();
        restoreColor();
    }

    public synchronized static void flush() {
        writer.flush();
    }

    public synchronized static int[] getCursorPosition() throws IOException {
        System.out.printf("%c[6n%n", escCode);

        InputStreamReader reader = new InputStreamReader(new FileInputStream(FileDescriptor.in));
        StringBuilder response = new StringBuilder();
        int c;
        while ((c = reader.read()) != -1) {
            if (c == '\n') {
                break;
            }
            response.append((char) c);
        }

        String ans = response.toString();
        String pattern = "\\D*(\\d+);(\\d+)R";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(ans);
        if (m.find()) {
            int rows = Math.max(24, Integer.parseInt(m.group(1)) - 1);
            int cols = Math.max(70, Integer.parseInt(m.group(2)));
            return new int[]{rows, cols};
        }
        else {
            return new int[]{24, 80};
        }
    }

    public synchronized static void updateConsoleSize() {
        try {
            moveCursorTo(999, 999);

            int[] cursorPosition = getCursorPosition();
            height = cursorPosition[0];
            width = cursorPosition[1];
        }
        catch (Exception e) {
            width = 80;
            height = 24;
        }
    }
}
