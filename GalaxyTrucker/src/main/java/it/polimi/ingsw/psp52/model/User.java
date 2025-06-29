package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.util.HashUtil;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.io.Serializable;

public class User implements Serializable {
    private static long usersCreated = 0;
    private final long id;
    private String username;
    private transient String password;

    private transient Player player;

    private transient VirtualView virtualView;

    public User(UserCredentials credentials) {
        this.id = usersCreated++;
        this.username = credentials.username();
        this.password = HashUtil.getHash(credentials.password());
    }

    private User(long id, String username, String password) {
        this.id = id;
        usersCreated = id + 1;
        this.username = username;
        this.password = password;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof User u)) {
            return false;
        }
        return id == u.getId() && username.equals(u.getUsername());
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Gets the username and trims it if it is longer than {@code maxLength}, adding trailing '...'.
     * @param maxLength     the maximum length of the returned username.
     *                      If the '...' need to be added, they're accounted for
     * @return              the trimmed username
     */
    public String getDisplayUsername(int maxLength) {
        if (username.length() > maxLength) {
            return username.substring(0, maxLength - 3) + "...";
        }
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (password.equals(HashUtil.getHash(oldPassword))) {
            this.password = HashUtil.getHash(newPassword);
            return true;
        }
        return false;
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

    /**
     * Sets this user's {@code virtualView} to the parameter passed.
     * If not null, the virtualView's user is set as this user.
     * @param virtualView       the view to bind to the user
     */
    public void setVirtualView(VirtualView virtualView) {
        this.virtualView = virtualView;
        if (virtualView != null) {
            virtualView.setUser(this);
        }
    }

    public String toCSV() {
        return id + "," + username + "," + password;
    }

    public static User fromCSV(String line) {
        try {
            String[] fields = line.split(",");
            if (fields.length == 3) {
                long id = Long.parseLong(fields[0]);
                String nickname = fields[1];
                String password = fields[2];
                return new User(id, nickname, password);
            }
        }
        catch (Exception e) {
            // Ignore and return null
        }
        return null;
    }
}