package it.polimi.ingsw.psp52.view.messages.dto;

import java.io.Serializable;

public record ComponentChoice(int row, int col) implements Serializable {
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ComponentChoice(int row1, int col1)) {
            return row == row1 && col == col1;
        }
        return false;
    }
}
