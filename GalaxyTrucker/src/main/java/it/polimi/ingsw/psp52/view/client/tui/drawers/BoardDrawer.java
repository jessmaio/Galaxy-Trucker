package it.polimi.ingsw.psp52.view.client.tui.drawers;

import it.polimi.ingsw.psp52.model.Board;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

import java.util.List;

public class BoardDrawer implements Drawer {
    private final Board board;
    private final List<Player> players;

    public BoardDrawer(Board board, List<Player> players) {
        this.board = board;
        this.players = players;
    }

    public Integer[] getDimensions() {
        int rows = 0;
        int cols = 0;
        switch (board.getPath().length) {
            case 18 -> { // First flight, one
                rows = 5;
                cols = 8;
            }
            case 24 -> { // Two
                rows = 6;
                cols = 19;
            }
        }
        return new Integer[]{rows, cols};
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        int rows = 0;
        int cols = 0;
        switch (board.getPath().length) {
            case 18 -> { // First flight, one
                rows = 5;
                cols = 6;
            }
            case 24 -> { // Two
                rows = 6;
                cols = 8;
            }
        }
        int index = 0;
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();

        // Top row (left to right)
        for (int j = 0; j < cols && index < board.getPath().length; j++) {
            int numberLabel = -1;
            for (int k = 0; k < board.getStartPositions().length; k++) {
                if (board.getStartPositions()[k] == index) {
                    numberLabel = k;
                    break;
                }
            }
            if (numberLabel != -1) {
                ConsoleUtils.printTo(String.valueOf(numberLabel + 1), baseRow - 1, baseCol + (j + 1) * 2);
            }
            printPosition(Direction.RIGHT, index, baseRow, baseCol + (j + 1) * 2);
            index++;
        }

        // Right column (top to bottom, excluding top and bottom corners)
        for (int i = 1; i < rows - 1 && index < board.getPath().length; i++) {
            printPosition(Direction.DOWN, index, baseRow + i, baseCol + (cols + 1) * 2);
            index++;
        }

        // Bottom row (right to left)
        for (int j = cols; j > 0 && index < board.getPath().length; j--) {
            printPosition(Direction.LEFT, index, baseRow + (rows - 1), baseCol + j * 2);
            index++;
        }

        // Left column (bottom to top, excluding top and bottom corners)
        for (int i = rows - 2; i > 0 && index < board.getPath().length; i--) {
            printPosition(Direction.UP, index, baseRow + i, baseCol);
            index++;
        }

        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
    }

    private void printPosition(Direction direction, int index, int row, int col) {
        if (board.getPath()[index].isOccupied()) {
            Player player = players.stream().filter((p) -> p.getPosition() == index).findFirst().orElse(null);
            if (player != null) {
                ConsoleColor playerColor;
                if (player.isConnected()) {
                    playerColor = ConsoleColor.valueOf(player.getColor().name());
                }
                else {
                    playerColor = ConsoleColor.GREY;
                }
                switch (direction) {
                    case UP -> ConsoleUtils.printTo(new ConsoleString("▲", playerColor), row, col);
                    case DOWN -> ConsoleUtils.printTo(new ConsoleString("▼", playerColor), row, col);
                    case LEFT -> ConsoleUtils.printTo(new ConsoleString("◀", playerColor), row, col);
                    case RIGHT -> ConsoleUtils.printTo(new ConsoleString("▶", playerColor), row, col);
                }
            }
            else {
                switch (direction) {
                    case UP -> ConsoleUtils.printTo(new ConsoleString("△", ConsoleColor.WHITE), row, col);
                    case DOWN -> ConsoleUtils.printTo(new ConsoleString("▽", ConsoleColor.WHITE), row, col);
                    case LEFT -> ConsoleUtils.printTo(new ConsoleString("◁", ConsoleColor.WHITE), row, col);
                    case RIGHT -> ConsoleUtils.printTo(new ConsoleString("▷", ConsoleColor.WHITE), row, col);
                }
            }
        }
        else {
            switch (direction) {
                case UP -> ConsoleUtils.printTo(new ConsoleString("△", ConsoleColor.WHITE), row, col);
                case DOWN -> ConsoleUtils.printTo(new ConsoleString("▽", ConsoleColor.WHITE), row, col);
                case LEFT -> ConsoleUtils.printTo(new ConsoleString("◁", ConsoleColor.WHITE), row, col);
                case RIGHT -> ConsoleUtils.printTo(new ConsoleString("▷", ConsoleColor.WHITE), row, col);
            }
        }
    }
}
