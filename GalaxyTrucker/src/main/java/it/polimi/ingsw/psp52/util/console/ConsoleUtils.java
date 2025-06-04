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

    private static boolean cursorMem = false;

    private static ConsoleColor currentColor;
    private static ConsoleColor savedColor;
    private static boolean colorMem = false;

    public static final Object lock = new Object();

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

    public static void clearScreen() {
        synchronized (lock) {
            writer.printf("%c[2J", escCode);
            flush();
        }
    }

    public static void clearScreen(int option) {
        synchronized (lock) {
            writer.printf("%c[%dJ", escCode, Math.max(0, Math.min(3, option)));
            flush();
        }
    }

    public static void clearLine() {
        synchronized (lock) {
            writer.printf("%c[2K", escCode);
            flush();
        }
    }

    public static void moveCursorTo(int row, int column) {
        synchronized (lock) {
            writer.printf("%c[%d;%df", escCode, row, column);
        }
    }

    /**
     * Saves the current cursor position.
     * Only one position can be saved, so before another call,
     * the position must be restored by {@code restoreCursorPosition()}.
     */
    public static void saveCursorPosition() {
        synchronized (lock) {
            if (cursorMem) {
                return;
            }
            if (OS_NAME.contains("mac")) {
                writer.printf("%c7", escCode);
            }
            else {
                writer.printf("%c[s", escCode);
            }
            cursorMem = true;
        }
    }

    /**
     * Restores the previously saved position.
     * After this function, {@code saveCursorPosition()} can be called again to save a new position.
     */
    public static void restoreCursorPosition() {
        synchronized (lock) {
            if (OS_NAME.contains("mac")) {
                writer.printf("%c8", escCode);
            }
            else {
                writer.printf("%c[u", escCode);
            }
            cursorMem = false;
        }
    }

    public static void setColor(ConsoleColor color) {
        synchronized (lock) {
            writer.printf(String.format("%c[38;5;%dm", escCode, color.ordinal()));
            currentColor = color;
        }
    }

    /**
     * Saves the current console color.
     * Only one color can be saved, so before another call,
     * the color must be restored by {@code restoreColor()}.
     */
    public static void saveColor() {
        synchronized (lock) {
            if (colorMem) {
                return;
            }
            colorMem = true;
            savedColor = currentColor;
        }
    }

    /**
     * Restores the previously saved color.
     * After this function, {@code saveColor()} can be called again to save a new color.
     */
    public static void restoreColor() {
        synchronized (lock) {
            if (savedColor != null) {
                setColor(savedColor);
            }
            colorMem = false;
        }
    }

    public static void setBgColor(ConsoleColor color) {
        synchronized (lock) {
            writer.printf(String.format("%c[48;5;%dm", escCode, color.ordinal()));
        }
    }

    public static void highlight() {
        synchronized (lock) {
            writer.printf(String.format("%c[7m", escCode));
        }
    }

    public static String getColoredString(String str, ConsoleColor color) {
        synchronized (lock) {
            return String.format("%c[38;5;%dm%s%s", escCode, color.ordinal(), str, COLOR_RESET);
        }
    }

    public static void print(ConsoleString consoleString) {
        synchronized (lock) {
            writer.printf(String.format("%c[38;5;%dm", escCode, consoleString.color().ordinal()) + consoleString.str());
            currentColor = consoleString.color();
            flush();
        }
    }

    public static void print(String string) {
        synchronized (lock) {
            writer.printf(COLOR_RESET + string);
            flush();
        }
    }

    public static void printTo(ConsoleString consoleString, int row, int column) {
        synchronized (lock) {
            moveCursorTo(row, column);
            print(consoleString);
        }
    }

    public static void printTo(String string, int row, int column) {
        synchronized (lock) {
            moveCursorTo(row, column);
            print(string);
        }
    }

    public static void printToAndRestore(ConsoleString consoleString, int row, int column) {
        synchronized (lock) {
            saveCursorPosition();
            saveColor();
            printTo(consoleString, row, column);
            restoreCursorPosition();
            restoreColor();
        }
    }

    public static void printToAndRestore(String string, int row, int column) {
        synchronized (lock) {
            saveCursorPosition();
            saveColor();
            printTo(string, row, column);
            restoreCursorPosition();
            restoreColor();
        }
    }

    public static void flush() {
        synchronized (lock) {
            writer.flush();
        }
    }

    public static int[] getCursorPosition() throws IOException {
        synchronized (lock) {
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
                int rows = Math.max(24, Integer.parseInt(m.group(1)));
                int cols = Math.max(70, Integer.parseInt(m.group(2)));
                return new int[]{rows, cols};
            } else {
                return new int[]{24, 80};
            }
        }
    }

    public static void updateConsoleSize() {
        synchronized (lock) {
            try {
                moveCursorTo(999, 999);

                int[] cursorPosition = getCursorPosition();
                height = cursorPosition[0];
                width = cursorPosition[1];
            } catch (Exception e) {
                width = 80;
                height = 24;
            }
        }
    }
}
