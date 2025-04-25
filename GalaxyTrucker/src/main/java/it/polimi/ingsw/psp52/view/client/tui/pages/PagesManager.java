package it.polimi.ingsw.psp52.view.client.tui.pages;

public class PagesManager {

    public void execute(){
        LoginPage loginPage = new LoginPage();
        loginPage.executeCommand();
        LobbyPage lobbyPage = new LobbyPage();
        lobbyPage.executeCommand();
    }

}
