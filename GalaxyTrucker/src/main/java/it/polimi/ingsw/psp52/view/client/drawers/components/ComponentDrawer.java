package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

public abstract class ComponentDrawer {
    protected final static ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

    public abstract void draw(int baseRow, int baseCol);

    protected ConsoleString[][] combineWithConnectors(Component component, ConsoleString[][] componentMatrix) {
        ConsoleString[][] connectorsMatrix = ConnectorDrawer.drawConnectors(component.getConnectors());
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

    protected void print(ConsoleString[][] matrix, int baseRow, int baseCol) {
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                ConsoleUtils.moveCursorTo(baseRow + i, baseCol + j);
                ConsoleUtils.print(matrix[i][j]);
            }
        }
        ConsoleUtils.flush();
    }
}
