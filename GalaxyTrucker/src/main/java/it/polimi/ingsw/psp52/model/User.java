package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.io.Serializable;

public class User implements Serializable {
    private static long usersCreated = 0;
    private final long id;
    private final UserCredentials credentials;

    private Player player;

    private VirtualView virtualView;

    public User(UserCredentials credentials) {
        this.id = usersCreated++;
        this.credentials = credentials;
    }

    private User(long id, UserCredentials credentials) {
        this.id = id;
        this.credentials = credentials;
    }

    public long getId() {
        return id;
    }

    public UserCredentials getCredentials() {
        return credentials;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public VirtualView getVirtualView() {
        return virtualView;
    }

    public void setVirtualView(VirtualView virtualView) {
        this.virtualView = virtualView;
        if (virtualView.getUser() == null) {
            virtualView.setUser(this);
        }
    }

    public String toCSV() {
        return id + "," + credentials.getNickname() + "," + credentials.getPassword();
    }

    public static User fromCSV(String line) {
        try {
            String[] fields = line.split(",");
            if (fields.length == 3) {
                long id = Long.parseLong(fields[0]);
                String nickname = fields[1];
                String password = fields[2];
                UserCredentials credentials = new UserCredentials(nickname, password);
                return new User(id, credentials);
            }
        }
        catch (Exception e) {
            // Ignore and return null
        }
        return null;
    }
}