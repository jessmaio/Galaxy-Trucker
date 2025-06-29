package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.Server;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.util.HashUtil;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AccessController {

    private final static AccessController instance = new AccessController();

    private final List<User> users = new ArrayList<>();

    private final MessageDispatcher accessDispatcher = new MessageDispatcher();

    private final int syncTime = 2;

    private AccessController() {
        accessDispatcher.registerHandler("users/login", this::login, UserCredentials.class, User.class);
        accessDispatcher.registerHandler("users/signup", this::signup, UserCredentials.class, User.class);

        try {
            readUsersFromFile();
        }
        catch (IOException e) {
            System.out.println("Error reading users from file: " + e.getMessage());
        }

        // Sync users
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::syncUsers, 0, syncTime, TimeUnit.MINUTES);
    }

    /**
     * Gets the {@link AccessController} instance.
     * @return                  the {@link AccessController} instance.
     */
    public static AccessController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return accessDispatcher;
    }

    /**
     * Handler for login operation.
     * @param virtualView       the caller's virtual view
     * @param credentials       the caller's user credentials
     * @return                  a message containing the user as the body if the user exists and no other view is connected to it,
     *                          otherwise an error message
     */
    public Message<User> login(VirtualView virtualView, UserCredentials credentials) {
        if (virtualView.getUser() == null) {
            synchronized (users) {
                User user = users.stream()
                        .filter((u) -> u.getUsername().equals(credentials.username()) &&
                                u.getPassword().equals(HashUtil.getHash(credentials.password()))).findFirst().orElse(null);
                if (user != null &&
                        (user.getVirtualView() == null || System.currentTimeMillis() - user.getVirtualView().getLastPingTime() > Server.getTimeout())) {
                    user.setVirtualView(virtualView);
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

    /**
     * Handler for sign up operation.
     * @param virtualView       the caller's virtual view
     * @param credentials       the caller's user credentials
     * @return                  a message containing the user as the body if the user doesn't exist and has been created,
     *                          otherwise an error message
     */
    public Message<User> signup(VirtualView virtualView, UserCredentials credentials) {
        if (virtualView.getUser() == null) {
            synchronized (users) {
                if (users.stream().noneMatch(u -> u.getUsername().equals(credentials.username()))) {
                    User user = new User(credentials);
                    users.add(user);
                    appendUserToFile(user);
                    user.setVirtualView(virtualView);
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
        synchronized (users) {
            try {
                writeUsersToFile();
            }
            catch (IOException e) {
                System.out.println("Error writing users to file: " + e.getMessage());
            }
        }
    }

    /**
     * Reads users from file and imports them into {@code users}.
     * @throws IOException      if the file hasn't been found or can't be opened
     */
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

    /**
     * Syncs all {@code users} to the users file.
     * @throws IOException      if the file hasn't been found or can't be opened
     */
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

    /**
     * Appends {@code user} to the users file.
     * @param user              the user to append
     */
    public void appendUserToFile(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.csv", true))) {
            writer.write(user.toCSV());
            writer.newLine();
        } catch (IOException e) {
            // Do nothing
        }
    }
}
