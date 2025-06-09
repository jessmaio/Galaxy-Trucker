package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.Drawer;

public abstract class ComponentDrawer implements Drawer {
    protected static final ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

    protected abstract ConsoleString[][] getMatrix();

    protected ConsoleString[][] combineWithConnectors(Component component, ConsoleString[][] componentMatrix) {
        ConsoleString[][] connectorsMatrix = ConnectorDrawer.draw(component.getConnectors());
        ConsoleString[][] combinedMatrix = new ConsoleString[componentMatrix.length][componentMatrix[0].length];
        for (int i = 0; i < combinedMatrix.length; i++) {
            for (int j = 0; j < combinedMatrix[i].length; j++) {
                if (componentMatrix[i][j].str().equals(" ")) {
                    combinedMatrix[i][j] = connectorsMatrix[i][j];
                }
                else {
                    combinedMatrix[i][j] = componentMatrix[i][j];
                }
            }
        }
        return combinedMatrix;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleString[][] matrix = getMatrix();
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                ConsoleUtils.printTo(matrix[i][j], baseRow + i, baseCol + j);
            }
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
        ConsoleUtils.flush();
    }

    public void draw(int baseRow, int baseCol, ConsoleColor color) {
        ConsoleString[][] matrix = getMatrix();
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                ConsoleString print = new ConsoleString(matrix[i][j].str(), color);
                ConsoleUtils.printTo(print, baseRow + i, baseCol + j);
            }
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
        ConsoleUtils.flush();
    }
}
