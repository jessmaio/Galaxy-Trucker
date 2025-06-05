package it.polimi.ingsw.psp52.gui.game.ShipBuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.gui.GuiPageController;
import it.polimi.ingsw.psp52.model.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;


public class GuiShipBuildController extends GuiPageController {
    @FXML private ImageView spaceshipIcon;
    @FXML private ImageView boardIcon;
    @FXML private ImageView rocketIcon;
    @FXML private TilePane componentsTilePane;
    @FXML private ScrollPane componentsScrollPane;
    private Game currentGame;
    private GuiShipBuild shipBuild;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        currentGame = ClientController.getInstance().getCurrentGame();
        startListeningForGameUpdates(currentGame);

        setLocalPlayer();

        shipBuild = new GuiShipBuild(currentGame, componentsTilePane, componentsScrollPane, spaceshipIcon, boardIcon, rocketIcon);

        shipBuild.loadIcons();
        shipBuild.initializeComponentsTilePane();
        shipBuild.loadComponents(currentGame.getComponents());

    }
    @Override
    protected void handleGameUpdate(Game gameUpdate) {
        shipBuild.updateGame(gameUpdate);
    }
    public void setLocalPlayer(){
        User localUser = ClientController.getInstance().getUser();
        if (localUser != null) {
            currentGame.getActivePlayers().stream()
                    .filter(p -> p.getUser().equals(localUser))
                    .findFirst()
                    .ifPresent(localUser::setPlayer);
        }
    }

    public void rotateLeft(ActionEvent actionEvent) {
        System.out.println("rotateLeft");
    }

    public void rotateRight(ActionEvent actionEvent) {
        System.out.println("rotateRight");
    }

}
