package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.*;
import javafx.scene.effect.ColorAdjust;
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
    }

    private ImageView createRocket(PlayerColor playerColor, boolean connected) {
        String color;
        if(connected) {
            color = playerColor.toString().toLowerCase();
        }
        else{
            color = "grey";
        }
        ImageView rocket = new ImageView(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/rockets/" + color + "-rocket.png"))));
        rocket.setFitHeight(35);
        rocket.setPreserveRatio(true);
        rocket.setSmooth(true);
        return rocket;
    }

    private void setRocketPosition(ImageView rocket, double x, double y, double rotation){
        rocket.setLayoutX(x);
        rocket.setLayoutY(y);
        rocket.setRotate(rotation);
    }

    private void placeRocket(PlayerColor playerColor, int position, boolean connected) {
        ImageView rocket = createRocket(playerColor, connected);
        rocketsContainerPane.getChildren().add(rocket);
        setRocketPosition(rocket, boardPositions[position].getX(),
                boardPositions[position].getY(), boardPositions[position].getRotation());
    }

    public void drawAllRockets(List<Player> players) {
        rocketsContainerPane.getChildren().clear();
        for (Player player : players) {
            if(player.getPosition() != -1) {
                placeRocket(player.getColor(), player.getPosition(), player.isConnected());
            }
        }
    }

    public void drawPlayerRocket(ImageView rocketIcon, PlayerColor playerColor) {
        String color = playerColor.toString().toLowerCase();
        rocketIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/rockets/" + color +"-rocket.png"))));
    }

    public void createClickableHourglassCircles(double radius, AnchorPane anchorPane) {
        Circle clickableCircle1 = createCircle(639, 65, radius);
        Circle clickableCircle2 = createCircle(708, 93, radius);
        Circle clickableCircle3 = createCircle(748, 154, radius);
        ImageView circle1 = createCircleHourglass(639, 65, radius);
        ImageView circle2 = createCircleHourglass(708, 93, radius);
        ImageView circle3 = createCircleHourglass(748, 154, radius);
        anchorPane.getChildren().add(circle1);
        anchorPane.getChildren().add(circle2);
        anchorPane.getChildren().add(circle3);
        anchorPane.getChildren().add(clickableCircle1);
        anchorPane.getChildren().add(clickableCircle2);
        anchorPane.getChildren().add(clickableCircle3);
    }

    private ImageView createCircleHourglass(int x, int y, double radius) {
        ImageView circleIcon = new ImageView(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/assets/hourglass-icon.png"))));
        circleIcon.setFitHeight(radius*2);
        circleIcon.setLayoutX(x-(radius));
        circleIcon.setLayoutY(y-(radius));
        circleIcon.setPreserveRatio(true);
        circleIcon.setSmooth(true);
        circleIcon.setOpacity(0.0);
        return circleIcon;
    }

    private Circle createCircle(double x, double y, double radius){
        Circle circle = new Circle();
        circle.setRadius(radius);
        circle.setLayoutX(x);
        circle.setLayoutY(y);
        circle.setOpacity(0.0);
        return circle;
    }

}
