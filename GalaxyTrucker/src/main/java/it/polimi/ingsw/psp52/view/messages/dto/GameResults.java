package it.polimi.ingsw.psp52.view.messages.dto;

import it.polimi.ingsw.psp52.model.Player;

import java.io.Serializable;

public record GameResults(Player player, int finishReward, int goodsValue, int bestShipAward, int componentsPenalty, int totalCredits) implements Serializable {

}
