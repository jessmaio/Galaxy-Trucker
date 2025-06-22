package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.Deck;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.cards.Card;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Objects;

public class GuiCardDrawer {

    public GuiCardDrawer() {

    }

    public void drawCard(Card card, StackPane pane, double height, boolean discovered) {
        if(pane != null) {
            if(card != null){
                ImageView icon;
                if(discovered){
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/images/" + card.getIcon()))));
                }else{
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/images/cards/card_back_" + card.getLevel().toString().toLowerCase() + ".jpg"))));
                }
                icon.setPreserveRatio(true);
                icon.setFitHeight(height);
                pane.getChildren().clear();
                pane.getChildren().add(icon);
            }
        }
    }

    public void drawDiscoveredDeck(Deck deck, HBox hBox) {
        if(deck != null) {
            List<Card> cards = deck.getCards();
            if(cards != null && cards.size() == 2) {
                drawDiscoveredCards(cards, hBox, 163, 80);
            }else if(cards != null && cards.size() == 3) {
                drawDiscoveredCards(cards, hBox, 40, 40);
            }
        }
    }

    private void drawDiscoveredCards(List<Card> cards, HBox hBox,
                                     int leftPaddingHBox, int rightMarginPanes) {
        hBox.setPadding(new Insets(0, 0, 0, leftPaddingHBox));
        for(Card card : cards) {
            StackPane pane = new StackPane();
            hBox.getChildren().add(pane);
            HBox.setMargin(pane, new Insets(20, rightMarginPanes, 0, 0));
            drawCard(card, pane, 350, true);
        }
    }
}
