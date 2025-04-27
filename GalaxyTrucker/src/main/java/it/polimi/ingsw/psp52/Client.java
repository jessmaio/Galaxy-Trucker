package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Arrays;

public class Client extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Client.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        ClientController.getInstance().run(doRunCLI(args));
        if (doRunCLI(args)) {
            runCLI(args);
        }
        else {
            launch();
        }
    }

    public static void runCLI(String[] args) {

    }

    private static boolean doRunCLI(String[] args) {
        return Arrays.asList(args).contains("--cli");
    }
}