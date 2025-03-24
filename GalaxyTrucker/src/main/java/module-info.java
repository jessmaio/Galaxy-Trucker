module it.polimi.ingsw.psp52 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.jdi;


    opens it.polimi.ingsw.psp52 to javafx.fxml;
    exports it.polimi.ingsw.psp52;
}