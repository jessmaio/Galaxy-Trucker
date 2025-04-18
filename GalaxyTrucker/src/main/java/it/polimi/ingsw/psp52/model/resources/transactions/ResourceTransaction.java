package it.polimi.ingsw.psp52.model.resources.transactions;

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
