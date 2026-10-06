package controller.client.pages.gui;

import view.client.pages.Page;
import view.messages.Message;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

import java.util.Map;

public abstract class GuiPageController implements Page {
    @FXML
    protected BorderPane contentRoot;

    public BorderPane getContentRoot() {
        return contentRoot;
    }

    public void setContentRoot(BorderPane root) {
        this.contentRoot = root;
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        // Default implementation does nothing
    }

    @Override
    public void forwardMessage(Message<?> message) {
        // Default implementation does nothing
    }

    public void updateBackgroundForScene(String sceneFileName) {
        String backgroundStyle = switch (sceneFileName) {
            case "connect", "access", "lobby", "before_start" -> "initial-background";
            default -> "default-background";
        };
        contentRoot.getStyleClass().removeIf(style -> style.endsWith("-background"));
        contentRoot.getStyleClass().add(backgroundStyle);
    }
}
