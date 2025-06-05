package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.util.Objects;

public class GuiPageController {
    private long currentGameSerial;

    @FXML
    protected BorderPane contentRoot;

    public void setContentRoot(BorderPane root) {
        this.contentRoot = root;
    }

    public void switchPage(String sceneFileName) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource(
                        "/it/polimi/ingsw/psp52/" + sceneFileName + ".fxml"))
        );
        Parent newPage = loader.load();
        contentRoot.setCenter(newPage);
        contentRoot.setBottom(null);
        updateBackgroundForScene(sceneFileName);
        Object ctrl = loader.getController();
        if (ctrl instanceof GuiPageController) {
            ((GuiPageController) ctrl).setContentRoot(contentRoot);
        }
    }

    protected void updateBackgroundForScene(String sceneFileName) {
        String backgroundStyle = switch (sceneFileName) {
            case "serverConnection", "login", "lobby", "waitingRoom" -> "initial-background";
            default -> "default-background";
        };
        contentRoot.getStyleClass().removeIf(style -> style.endsWith("-background"));
        contentRoot.getStyleClass().add(backgroundStyle);
    }

    protected void startListeningForGameUpdates(Game initialGame) {
        if (initialGame != null) {
            this.currentGameSerial = initialGame.getSerial();
        }
        ClientController.getInstance()
                .getClientView()
                .addGuiListener(this::onServerMessage);
    }

    private void onServerMessage(Message<?> message) {
        if (!ServerMessageType.GAME_MODEL.name().equals(message.getType())) return;
        Game updated = (Game) message.getBody();
        if (updated.getSerial() <= currentGameSerial) return;
        currentGameSerial = updated.getSerial();

        Platform.runLater(() -> handleGameUpdate(updated));
    }
    // Subclasses Override this method to handle game updates
    protected void handleGameUpdate(Game updated){};

}
