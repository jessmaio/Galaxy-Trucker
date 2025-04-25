module it.polimi.ingsw.psp52 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.jdi;
    requires java.desktop;


    opens it.polimi.ingsw.psp52 to javafx.fxml;
    exports it.polimi.ingsw.psp52;
}