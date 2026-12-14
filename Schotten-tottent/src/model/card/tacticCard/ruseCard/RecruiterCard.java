package model.card.tacticCard.ruseCard;

import java.util.ArrayList;
import java.util.List;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.DeckState;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import model.card.Card;
import model.player.Player;
import view.GameDisplay;

public class RecruiterCard extends RuseCard {

    public RecruiterCard() {
        super(
            "Draw three cards, then return two cards from your hand to the bottom of their respective decks.",
            "Recruiter"
        );
    }

    
    @Override
    public void applyEffect(Player player, Game game) {

        Player opponent = game.getPlayers().get(0) == player
                ? game.getPlayers().get(1)
                : game.getPlayers().get(0);

        // STEP 1: Draw three cards

        for (int i = 0; i < 3; i++) {

            List<DeckState> decksState = game.getDecksState();

            List<Choice> deckChoices = new ArrayList<>();

            deckChoices.add(new Choice(
                1,
                "Clan Deck",
                "Draw a Clan card.",
                decksState.get(0).getRemainingCards() > 0
            ));

            deckChoices.add(new Choice(
                2,
                "Tactic Deck",
                "Draw a Tactic card.",
                decksState.get(1).getRemainingCards() > 0
            ));

            GameMessage drawRequest = new GameMessage(
                MessageType.REQUEST,
                "Choose a deck to draw from (" + (i + 1) + "/3).",
                new BoardState(game.getBattlefields(), game.getDecksState()),
                GameDisplay.displayGame(
                    game.getBattlefields(), player, opponent, game.getDecksState()
                ),
                player.getCards(),
                deckChoices
            );

            PlayerResponse drawResponse = player.receive(drawRequest);

            if (drawResponse == null || drawResponse.getChoice() == null) {
                throw new IllegalStateException("Invalid deck choice.");
            }

            Choice choice = drawResponse.getChoice();

            if (!choice.isAvailable()) {
                throw new IllegalStateException("Selected deck is empty.");
            }

            Card drawnCard = game.drawCardFromDeck(choice.getId());

            if (drawnCard == null) {
                throw new IllegalStateException("Unable to draw a card.");
            }

            player.addCard(drawnCard);
            GameMessage.incrementWorkflowId();
        }

        // STEP 2: Return two cards to their respective decks

        for (int i = 0; i < 2; i++) {

            List<Choice> cardChoices = new ArrayList<>();

            List<Card> hand = player.getCards();

            for (int j = 0; j < hand.size(); j++) {

                Card card = hand.get(j);

                cardChoices.add(new Choice(
                    j + 1,
                    card.toString(),
                    card.getDescription(),
                    true
                ));
            }

            GameMessage returnRequest = new GameMessage(
                MessageType.REQUEST,
                "Choose a card to return to the bottom of its deck (" + (i + 1) + "/2).",
                new BoardState(game.getBattlefields(), game.getDecksState()),
                GameDisplay.displayGame(
                    game.getBattlefields(), player, opponent, game.getDecksState()
                ),
                player.getCards(),
                cardChoices
            );

            PlayerResponse returnResponse = player.receive(returnRequest);

            if (returnResponse == null || returnResponse.getChoice() == null) {
                throw new IllegalStateException("Invalid card choice.");
            }

            int cardIndex = returnResponse.getChoice().getId() - 1;

            if (cardIndex < 0 || cardIndex >= hand.size()) {
                throw new IllegalStateException("Invalid card index.");
            }

            Card selectedCard = hand.get(cardIndex);

            player.removeCard(selectedCard);
            game.returnCardToBottom(selectedCard);
            GameMessage.incrementWorkflowId();
        }
    }


    @Override
    public boolean isPlayable(Player player, Game game) {
        int totalCards = 0;
        for (DeckState deckState : game.getDecksState()) {
            totalCards += deckState.getRemainingCards();
        }
        return totalCards >= 3;
    }
    
}
