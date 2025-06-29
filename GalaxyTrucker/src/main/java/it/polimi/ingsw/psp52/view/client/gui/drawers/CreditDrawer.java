package it.polimi.ingsw.psp52.view.client.gui.drawers;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public final class CreditDrawer {
    static int[] bankNotes = {50, 10, 5, 2, 1};
    public CreditDrawer() {}

    public static void drawCredits(AnchorPane anchorPane, int creditsRemaining) {
        anchorPane.getChildren().clear();
        int layoutX = 0;
        int bankNoteIndex = 0;
        while(creditsRemaining > 0) {
            int bankNoteCount = creditsRemaining / bankNotes[bankNoteIndex];
            for (int i = 0; i < bankNoteCount; i++) {
                StackPane bankNote = new StackPane();
                bankNote.setLayoutX(layoutX);
                drawBankNoteIcon(bankNote, bankNoteIndex);
                anchorPane.getChildren().add(bankNote);
                layoutX += 40;
            }
            creditsRemaining %= bankNotes[bankNoteIndex];
            bankNoteIndex++;
        }
    }

    private static void drawBankNoteIcon(StackPane stackPane, int bankNoteIndex) {
        ImageView bankNoteIcon = new ImageView(new Image(Objects.requireNonNull(GuiResourceDrawer.class
                .getResourceAsStream("/images/assets/credits/" + bankNotes[bankNoteIndex] + ".png"))));
        bankNoteIcon.setFitWidth(80);
        bankNoteIcon.setPreserveRatio(true);
        stackPane.getChildren().add(bankNoteIcon);
    }
}
