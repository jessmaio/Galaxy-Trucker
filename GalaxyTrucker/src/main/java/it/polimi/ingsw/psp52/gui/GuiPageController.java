package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.view.client.pages.Page;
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
        // Display the new page
        contentRoot.setCenter(newPage);
        // Wire the child controller's contentRoot if it's a GuiPageController
        Object ctrl = loader.getController();
        if (ctrl instanceof GuiPageController) {
            ((GuiPageController) ctrl).setContentRoot(contentRoot);
        }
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
        System.out.println("[GUI] onServerMessage tipo=" + message.getType());
        if (!ServerMessageType.GAME_MODEL.name().equals(message.getType())) return;
        Game updated = (Game) message.getBody();
        if (updated.getSerial() <= currentGameSerial) return;
        currentGameSerial = updated.getSerial();

        Platform.runLater(() -> handleGameUpdate(updated));
    }

    protected void handleGameUpdate(Game updated){};

}
