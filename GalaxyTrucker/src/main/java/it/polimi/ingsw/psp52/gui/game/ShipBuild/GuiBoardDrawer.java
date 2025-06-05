package it.polimi.ingsw.psp52.gui.game.ShipBuild;

import it.polimi.ingsw.psp52.model.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;


import java.util.List;
import java.util.Objects;

public class GuiBoardDrawer {
    BoardPosition[] boardPositions;
    GameLevel gameLevel;
    AnchorPane rocketsContainerPane;

    public GuiBoardDrawer(BoardPosition[] boardPositions, GameLevel gameLevel, AnchorPane rocketsContainerPane) {
        this.boardPositions = boardPositions;
        this.gameLevel = gameLevel;
        this.rocketsContainerPane = rocketsContainerPane;
        setCoordinates();
    }

    private void setCoordinates() {
        if(gameLevel.equals(GameLevel.TWO)){
            boardPositions[0] = new BoardPosition(177, 96, 66);
            boardPositions[1] = new BoardPosition(234, 74, 75);
            boardPositions[2] = new BoardPosition(294, 61, 83);
            boardPositions[3] = new BoardPosition(352, 55, 88);
            boardPositions[4] = new BoardPosition(413, 56, 95);
            boardPositions[5] = new BoardPosition(473, 63, 101);
            boardPositions[6] = new BoardPosition(530, 78, 110);

            //TODO: finire le coordinate
            for (int i = 7; i < boardPositions.length; i++) {
                boardPositions[i] = new BoardPosition(0,0,0);
            }
        }
        else{
            boardPositions[0] = new BoardPosition(195, 82, 70);
            boardPositions[1] = new BoardPosition(268, 59, 80);
            boardPositions[2] = new BoardPosition(344, 48, 87);
            boardPositions[3] = new BoardPosition(419, 49, 95);
            boardPositions[4] = new BoardPosition(496, 60, 106);

            //TODO: finire le coordinate
            for (int i = 5; i < boardPositions.length; i++) {
                boardPositions[i] = new BoardPosition(0,0,0);
            }
        }
    }

    private ImageView createRocket(PlayerColor playerColor) {
        ImageView rocket = new ImageView(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/rockets/" + playerColor.toString().toLowerCase() + "-rocket.png"))));
        rocket.setFitHeight(35);
        rocket.setPreserveRatio(true);
        return rocket;
    }

    private void setRocketPosition(ImageView rocket, double x, double y, double rotation){
        rocket.setLayoutX(x);
        rocket.setLayoutY(y);
        rocket.setRotate(rotation);
    }

    private void placeRocket(PlayerColor playerColor, int position) {
        ImageView rocket = createRocket(playerColor);
        rocketsContainerPane.getChildren().add(rocket);
        setRocketPosition(rocket, boardPositions[position].getLeft(),
                boardPositions[position].getRight(), boardPositions[position].getRotation());
    }

    public void drawAllRockets(List<Player> players) {
        rocketsContainerPane.getChildren().clear();
        for (Player player : players) {
            if(player.getPosition() != -1){
                placeRocket(player.getColor(), player.getPosition());
            }
        }
    }

    public void drawPlayerRocket(ImageView rocketIcon, PlayerColor playerColor) {
        String color = playerColor.toString().toLowerCase();
        rocketIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/rockets/" + color +"-rocket.png"))));
    }

    public void createClickableHourglassCircles(double radius, AnchorPane anchorPane) {
        Circle circle1 = createCircle(639, 65, radius);
        Circle circle2 = createCircle(708, 93, radius);
        Circle circle3 = createCircle(748, 154, radius);
        circle1.setFill(Color.RED);
        circle2.setFill(Color.RED);
        circle3.setFill(Color.RED);
        anchorPane.getChildren().add(circle1);
        anchorPane.getChildren().add(circle2);
        anchorPane.getChildren().add(circle3);
    }

    private Circle createCircle(double x, double y, double radius){
        Circle circle = new Circle();
        circle.setRadius(radius);
        circle.setLayoutX(x);
        circle.setLayoutY(y);
        return circle;
    }

}
