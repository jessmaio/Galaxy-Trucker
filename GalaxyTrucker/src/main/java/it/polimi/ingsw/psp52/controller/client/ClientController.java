package it.polimi.ingsw.psp52.controller.client;

import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.pages.PagesManager;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.Scanner;

public class ClientController {
    private final static ClientController instance = new ClientController();

    private ClientView clientView;

    private User user;

    private PagesManager pagesManager;

    private ClientController() {

    }

    public static ClientController getInstance() {
        return instance;
    }

    public PagesManager getPagesManager() {
        return pagesManager;
    }

    public ClientView getClientView() {
        return clientView;
    }

    public void setClientView(ClientView clientView) {
        this.clientView = clientView;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void run(boolean cli) {
        if (cli) {
            try {
                ConsoleUtils.clearScreen();
                Scanner scanner = new Scanner(System.in);
                ConsoleUtils.printTo("Resize the terminal if you want, then press ENTER", 10, 20);
                scanner.nextLine();
                ConsoleUtils.clearScreen();
                ConsoleUtils.printTo("Press ENTER to continue...", 10, 20);
                ConsoleUtils.updateConsoleSize();
            }
            catch (Exception e) {
                ConsoleUtils.printTo("Error: closing program", 11, 20);
            }
        }
        pagesManager = new PagesManager(cli);
    }

    public void pushMessage(Message<?> message) {
        pagesManager.getCurrentPage().forwardMessage(message);
    }
}
