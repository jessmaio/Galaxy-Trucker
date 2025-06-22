package it.polimi.ingsw.psp52.view.messages.dto;

import java.io.Serializable;

public record UserCredentials(String username, String password) implements Serializable {
    @Override
    public String toString() {
        return String.format("UserCredentials[username=%s, password=********]", username);
    }
}
