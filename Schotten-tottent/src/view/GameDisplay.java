
package view;

import java.util.List;

import controller.communication.DeckState;
import model.battlefield.Battlefield;
import model.player.Player;

public final class GameDisplay {

    private GameDisplay() {
    }

    public static String displayGame(
        List<Battlefield> battlefields,
        Player player,
        Player opponent,
        List<DeckState> decksState
    ) {
        StringBuilder display = new StringBuilder();

        // Opponent's hand
        display.append("=== OPPONENT ===\n");
        display.append("Cards in hand: ")
               .append(opponent.getCards().size())
               .append("\n\n");

        // Battlefields: 3 per row
        display.append("=== BATTLEFIELDS ===\n\n");

        int columnWidth = 50;

        for (int i = 0; i < battlefields.size(); i += 3) {

            int end = Math.min(i + 3, battlefields.size());

            // Battlefield numbers and status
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

            // North cards
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "North: " + battlefield.getNorth()
                ));
            }
            display.append("\n");

            // South cards
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "South: " + battlefield.getSouth()
                ));
            }

            display.append("\n\n");
        }

        // Player's hand
        display.append("=== YOUR HAND ===\n");

        int cardIndex = 1;

        for (var card : player.getCards()) {
            display.append(cardIndex++)
                   .append(". ")
                   .append(card)
                   .append("\n");
        }

        // Deck status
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
