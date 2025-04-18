package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.util.HashUtil;

public class UserCredentials {
    private String nickname;
    private String password;

    public UserCredentials(String nickname, String password) {
        this.nickname = nickname;
        this.password = HashUtil.getHash(password);
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        // TODO: check if other user has nickname
        this.nickname = nickname;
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
}
