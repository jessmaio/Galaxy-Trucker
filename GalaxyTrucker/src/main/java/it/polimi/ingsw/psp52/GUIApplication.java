package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.ConnectionType;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.awt.*;
import java.util.EnumMap;
import java.util.Objects;

public class GUIApplication extends Application {
    public static EnumMap<ConnectionType, String> defaultHosts = new EnumMap<>(ConnectionType.class);
    public static EnumMap<ConnectionType, Integer> defaultPorts = new EnumMap<>(ConnectionType.class);
    static {
        defaultHosts.put(ConnectionType.RMI, "localhost");
        defaultPorts.put(ConnectionType.RMI, 1099);

        defaultHosts.put(ConnectionType.TCP, "localhost");
        defaultPorts.put(ConnectionType.TCP, 45000);
    }

    private void setIcon(Stage stage) {
        String osName = System.getProperty("os.name").toLowerCase();
        Image icon = new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/icon.png")));
        stage.getIcons().add(icon);
        if (osName.contains("mac") && Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            java.awt.Image awtIcon = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/images/icon.png"));
            taskbar.setIconImage(awtIcon);
        }
    }

    @Override
    public void start(Stage stage) throws Exception {
        ClientController.getInstance().run(false);
        stage.setScene(ClientController.getInstance().getPagesManager().getScene());
        setIcon(stage);
        stage.setTitle("Galaxy Trucker");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.show();
    }
}