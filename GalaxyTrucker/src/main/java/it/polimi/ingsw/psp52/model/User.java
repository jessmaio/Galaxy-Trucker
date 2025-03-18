package it.polimi.ingsw.psp52.model;

public class User {
    long id;
    String nickname;

    public User(long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }

    public long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

}