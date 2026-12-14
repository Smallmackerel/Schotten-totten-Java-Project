package view;

import java.util.List;

import controller.communication.DeckState;
import model.battlefield.Battlefield;
import model.player.Player;
import model.player.PlayerSide;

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

        // Opponent information
        display.append("=== OPPONENT: ")
               .append(opponent.getName())
               .append(" ===\n");

        display.append("Cards in hand: ")
               .append(opponent.getCards().size())
               .append("\n\n");

        // Determine the player's orientation
        boolean isNorthPlayer = player.getSide() == PlayerSide.NORTH;

        String topSide = isNorthPlayer ? "SOUTH" : "NORTH";
        String bottomSide = isNorthPlayer ? "NORTH" : "SOUTH";

        // Battlefields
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

            // Top player's cards
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                List<?> cards = topSide.equals("NORTH")
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    topSide + ": " + cards
                ));
            }
            display.append("\n");

            // Bottom player's cards
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                List<?> cards = bottomSide.equals("NORTH")
                    ? battlefield.getNorth()
                    : battlefield.getSouth();

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    bottomSide + ": " + cards
                ));
            }
            display.append("\n");

            // Tactic cards on each battlefield
            for (int j = i; j < end; j++) {
                Battlefield battlefield = battlefields.get(j);

                display.append(String.format(
                    "%-" + columnWidth + "s",
                    "Tactic cards: " + battlefield.getCardsOnBattlefield()
                ));
            }

            display.append("\n\n");
        }

        // Current player's hand
        display.append("=== YOUR HAND: ")
               .append(player.getName())
               .append(" (")
               .append(player.getSide())
               .append(") ===\n");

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
