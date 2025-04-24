package it.polimi.ingsw.psp52.view.messages.bodies;

public record ResourceTransaction(
        ResourcePlacement from,
        ResourcePlacement to,
        int index,
        int row,
        int col,
        int slot
)
{

}
