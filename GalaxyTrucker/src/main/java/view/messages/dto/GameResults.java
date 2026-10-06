package view.messages.dto;

import model.Player;

import java.io.Serializable;

public record GameResults(Player player, int finishReward, int goodsValue, int bestShipAward, int componentsPenalty, int totalCredits) implements Serializable {

}
