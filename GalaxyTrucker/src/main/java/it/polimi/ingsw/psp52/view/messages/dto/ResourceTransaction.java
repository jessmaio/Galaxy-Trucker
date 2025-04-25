package it.polimi.ingsw.psp52.view.messages.dto;

import java.io.Serializable;

public record ResourceTransaction(
        ResourcePlacement from,
        ResourcePlacement to,
        int index,
        int row,
        int col,
        int slot
) implements Serializable
{

}
