
package view;

import java.util.List;

import controller.communication.DeckState;
import model.Battlefield;
import model.player.Player;

public final class GameDisplay {

    private GameDisplay() {
    }

    public static String displayGame(
        List<Battlefield> battlefields,
        Player player,
        Player playerAdverse,
        List<DeckState> decksState
    ) {
        StringBuilder display = new StringBuilder();

        // Main du joueur adverse
        display.append("=== ADVERSAIRE ===\n");
        display.append("Cartes en main : ")
               .append(playerAdverse.getCards().size())
               .append("\n\n");

        // Battlefields : 3 par ligne
        display.append("=== BATTLEFIELDS ===\n\n");

        int columnWidth = 50;

        for (int i = 0; i < battlefields.size(); i += 3) {

            int end = Math.min(i + 3, battlefields.size());

            // Numéros et état des Battlefields
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                String status = battlefield.getOwner() != null
                    ? " [CLAIMED: " + battlefield.getOwner().getName() + "]"
                    : " [NOT CLAIMED]";

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "Battlefield " + battlefield.getId() + status
                ));
            }
            display.append("\n");

            // Cartes North
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "North: " + battlefield.getNorth()
                ));
            }
            display.append("\n");

            // Cartes South
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "South: " + battlefield.getSouth()
                ));
            }

            display.append("\n\n");
        }

        // Main du joueur
        display.append("=== YOUR HAND ===\n");

        int cardIndex = 1;

        for (var card : player.getCards()) {
            display.append(cardIndex++)
                   .append(". ")
                   .append(card)
                   .append("\n");
        }

        // État des decks
        display.append("\n=== DECKS ===\n");

        for (DeckState deckState : decksState) {
            display.append(deckState.getDeckName())
                   .append(": ")
                   .append(deckState.getRemainingCards())
                   .append(" cards remaining\n");
        }

        return display.toString();
    }
}
