package it.polimi.ingsw.psp52.view.client.tui.commands;

import java.util.function.Consumer;

public record Command(String command, String description, Consumer<String[]> executor) {
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Command other) {
            return command.equals(other.command);
        }
        return false;
    }
}
