module it.polimi.ingsw.psp52 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.jdi;
    requires java.desktop;
    requires java.rmi;


    opens it.polimi.ingsw.psp52 to javafx.fxml;
    exports it.polimi.ingsw.psp52;

    exports it.polimi.ingsw.psp52.model to java.rmi;
    exports it.polimi.ingsw.psp52.model.cards to java.rmi;
    exports it.polimi.ingsw.psp52.model.components to java.rmi;
    exports it.polimi.ingsw.psp52.model.resources to java.rmi;
    exports it.polimi.ingsw.psp52.controller to java.rmi;
    exports it.polimi.ingsw.psp52.controller.client;
    exports it.polimi.ingsw.psp52.view.server to java.rmi;
    exports it.polimi.ingsw.psp52.view.client.network to java.rmi;
    exports it.polimi.ingsw.psp52.view.messages to java.rmi;
    exports it.polimi.ingsw.psp52.view.messages.dto to java.rmi;
    exports it.polimi.ingsw.psp52.controller.client.pages.gui;
    opens it.polimi.ingsw.psp52.controller.client.pages.gui to javafx.fxml;
    exports it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;
    opens it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild to javafx.fxml;
    exports it.polimi.ingsw.psp52.view.client.gui.drawers;
    opens it.polimi.ingsw.psp52.view.client.gui.drawers to javafx.fxml;
    exports it.polimi.ingsw.psp52.controller.client.pages.gui.game;
    opens it.polimi.ingsw.psp52.controller.client.pages.gui.game to javafx.fxml;
    exports it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;
    opens it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover to javafx.fxml;
}