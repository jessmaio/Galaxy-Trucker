package it.polimi.ingsw.psp52.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class User {
    private final long id;
    private String nickname;
    private String password;

    public User(long id, String nickname, String password) {
        this.id = id;
        this.nickname = nickname;
        this.password = getPasswordHash(password);
    }

    public long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (password.equals(getPasswordHash(oldPassword))) {
            this.password = getPasswordHash(newPassword);
            return true;
        }
        return false;
    }

    private String getPasswordHash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encodedHash);
        } catch (NoSuchAlgorithmException e) { // Shouldn't happen
            throw new RuntimeException(e);
        }
    }
}