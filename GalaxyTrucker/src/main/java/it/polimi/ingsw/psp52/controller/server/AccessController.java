package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.util.HashUtil;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.io.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class AccessController {

    private final static AccessController instance = new AccessController();

    private final List<User> users = new ArrayList<>();

    private final MessageDispatcher accessDispatcher = new MessageDispatcher();

    private AccessController() {
        accessDispatcher.registerHandler("users/login", this::login, UserCredentials.class, User.class);
        accessDispatcher.registerHandler("users/signup", this::signup, UserCredentials.class, User.class);

        try {
            readUsersFromFile();
        }
        catch (IOException e) {
            // Do nothing
        }

        // Thread to sync users
        new Thread(this::syncUsers).start();
    }

    public static AccessController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return accessDispatcher;
    }

    public Message<User> login(VirtualView virtualView, UserCredentials credentials) {
        if (virtualView.getUser() == null) {
            synchronized (users) {
                User user = users.stream()
                        .filter((u) -> u.getUsername().equals(credentials.username()) &&
                                u.getPassword().equals(HashUtil.getHash(credentials.password()))).findFirst().orElse(null);
                if (user != null && user.getVirtualView() == null) {
                    virtualView.setUser(user);
                    virtualView.getDispatcher().clearAll();
                    virtualView.getDispatcher().registerAllHandlers(HomeController.getInstance().getDispatcher());
                    return new Message<>(ServerMessageType.USER, user);
                }
                else if (user != null && user.getVirtualView() != null) {
                    return new Message<>(ServerMessageType.ERROR, "User is already connected", null);
                }
                else {
                    return new Message<>(ServerMessageType.ERROR, "Wrong username or password", null);
                }
            }
        }
        else {
            return new Message<>(ServerMessageType.USER, virtualView.getUser());
        }
    }

    public Message<User> signup(VirtualView virtualView, UserCredentials credentials) {
        if (virtualView.getUser() == null) {
            synchronized (users) {
                if (users.stream().noneMatch(u -> u.getUsername().equals(credentials.username()))) {
                    User user = new User(credentials);
                    users.add(user);
                    appendUserToFile(user);
                    virtualView.setUser(user);
                    virtualView.getDispatcher().clearAll();
                    virtualView.getDispatcher().registerAllHandlers(HomeController.getInstance().getDispatcher());
                    return new Message<>(ServerMessageType.USER, user);
                }
                else {
                    return new Message<>(ServerMessageType.ERROR, "User with this username already exists", null);
                }
            }
        }
        else {
            return new Message<>(ServerMessageType.USER, virtualView.getUser());
        }
    }

    /**
     * Syncs users to save file every 2 minutes
     */
    private void syncUsers() {
        // TODO: maybe exit condition
        try {
            while (true) {
                Thread.sleep(Duration.ofMinutes(2));
                synchronized (users) {
                    try {
                        writeUsersToFile();
                    }
                    catch (IOException e) {
                        // TODO: error handling
                        return;
                    }
                }
            }
        }
        catch (InterruptedException e) {
            // Do nothing
        }
    }

    public void readUsersFromFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.csv"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (users) {
                    users.add(User.fromCSV(line));
                }
            }
        }
    }

    public void writeUsersToFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.csv"))) {
            synchronized (users) {
                for (User user : users) {
                    writer.write(user.toCSV());
                    writer.newLine();
                }
            }
        }
    }

    public void appendUserToFile(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.csv", true))) {
            writer.write(user.toCSV());
            writer.newLine();
        } catch (IOException e) {
            // Do nothing
        }
    }
}
