package it.polimi.ingsw.psp52.gui;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;

public class GuiMain extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/psp52/login_test_scene.fxml")));
        if(root!=null){
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Galaxy Trucker");
            stage.setWidth(1920);
            stage.setHeight(1080);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.show();
        }
    }
}
