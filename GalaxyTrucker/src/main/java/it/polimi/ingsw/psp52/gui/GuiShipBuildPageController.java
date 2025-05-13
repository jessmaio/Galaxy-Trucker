package it.polimi.ingsw.psp52.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

public class GuiShipBuildPageController extends GuiPageControllers {

    @FXML
    private BorderPane contentRoot;
    @FXML
    private GridPane spaceshipGridPane;
    @FXML
    private GridPane reservedGridPane;

    @FXML
    private Label result;

    private int spaceshipRow = -1;
    private int spaceshipCol = -1;
    private StackPane[][] spaceship;

    private int reservedIndex = -1;
    private StackPane[] reservedComponents;



    private void initializeSpaceship(){
        for(int row = 0; row < spaceshipGridPane.getRowCount(); row++){
            for(int col = 0; col < spaceshipGridPane.getColumnCount(); col++){
                if(!((row==0 && (col!=2 && col!=4)) || (row==1 && (col==0 || col==6)) || (row==4 && col==3))){
                    StackPane stackPane = new StackPane();
                    spaceshipGridPane.add(stackPane, col, row);
                    spaceship[row][col] = stackPane;
                }
            }
        }
    }

    private void initializeReserved(){
        for(int col = 0; col < reservedGridPane.getColumnCount(); col++){
            StackPane stackPane = new StackPane();
            reservedGridPane.add(stackPane, col, 0);
            reservedComponents[col] = stackPane;
        }

    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        spaceship = new StackPane[spaceshipGridPane.getRowCount()][spaceshipGridPane.getColumnCount()];
        reservedComponents = new StackPane[reservedGridPane.getColumnCount()];
        initializeSpaceship();
        for (int row = 0; row < spaceship.length; row++) {
            for (int col = 0; col < spaceship[row].length; col++) {
                if (spaceship[row][col] != null) {
                    addSpaceshipPaneClickListener(spaceship[row][col], col, row);
                }
            }
        }

        initializeReserved();
        for (int i = 0; i < reservedComponents.length; i++) {
            addReservedPaneClickListener(reservedComponents[i], i);
        }

    }

    private void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                spaceshipRow = row;
                spaceshipCol = col;
                result.setText("Row: " + spaceshipRow + " Col: " + spaceshipCol);
            });
        }
    }

    private void addReservedPaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                reservedIndex = index;
                result.setText("Reserved: " + reservedIndex);
            });
        }
    }

    @FXML
    public void rotateLeft() {

    }

    @FXML
    public void rotateRight() {

    }

    @FXML
    public void rotateHourglass() {

    }
}
