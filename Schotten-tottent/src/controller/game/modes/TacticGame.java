package controller.game.modes;

import java.util.ArrayList;
import java.util.List;

import controller.communication.BoardState;
import controller.communication.Choice;
import controller.communication.DeckState;
import controller.communication.GameMessage;
import controller.communication.MessageType;
import controller.communication.PlayerResponse;
import controller.game.Game;
import controller.game.factory.GameMode;
import model.battlefield.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.card.tacticCard.TacticCard;
import model.card.tacticCard.eliteTroop.EliteTroopCard;
import model.deck.ClanDeck;
import model.deck.TacticDeck;
import model.player.Player;
import view.GameDisplay;

public class TacticGame extends Game{

    private static final int BATTLEFIELD_COUNT = 9;
    private static final int INITIAL_HAND_SIZE = 7;
    private final ClanDeck clanDeck = new ClanDeck();
    private final TacticDeck tacticDeck = new TacticDeck();
    private Player lastTacticPlayer = null;
    

    public TacticGame(List<Player> players) {
        super(GameMode.TACTIC, players);
        
        // Initialize battlefields
        for (int i = 0; i < BATTLEFIELD_COUNT; i++) {
            battlefields.add(new Battlefield());
        }

        // Deal initial cards
        for (Player player : players) {
            for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
                player.addCard(clanDeck.drawCard());
            }
        }
    }

    @Override
    public void play() {
        int skippedTurns = 0;

        while (!isGameOver()) {
            for (Player player : players) {

                GameMessage.incrementWorkflowId();

                if (!playCard(player)) {
                    skippedTurns++;

                    if (skippedTurns >= players.size()) {
                        System.out.println("No player can play. Game stopped.");
                        return;
                    }

                    continue;
                }

                GameMessage.incrementWorkflowId();

                skippedTurns = 0;

                drawCard(player);

                verifyAllClaims(player);

                if (isGameOver()) break;
            }
        }
    }

    protected boolean playCard(Player player) {

        Player opponent = players.get(0) == player ? players.get(1) : players.get(0);

        List<Choice> cardChoices = getCardChoices(player);

        if (!hasAvailableChoice(cardChoices)) {
            System.out.println(player.getName() + " has no playable card. Turn skipped.");
            return false;
        }

        GameMessage request = new GameMessage(
            MessageType.REQUEST,
            "Please choose the card you want to play.",
            new BoardState(battlefields, getDecksState()),
            GameDisplay.displayGame(battlefields, player, opponent, getDecksState()),
            player.getCards(),
            cardChoices
        );

        PlayerResponse response = player.receive(request);

        if (response == null || response.getChoice() == null) {
            throw new IllegalStateException("Invalid player response.");
        }

        Choice choice = response.getChoice();

        if (!choice.isAvailable()) {
            throw new IllegalStateException("The selected card cannot be played.");
        }

        Card card = player.getCardById(choice.getId());

        if (card == null) {
            throw new IllegalStateException("Card not found in the player's hand.");
        }

        player.removeCard(card);
        card.applyEffect(player, this);

        if (card instanceof TacticCard) {
            lastTacticPlayer = player;
        }

        return true;
    }


    protected void drawCard(Player player) {

        if (player.getCards().size() >= INITIAL_HAND_SIZE) {
            System.out.println("Your hand is full. You cannot draw another card.");
            return;
        }

        Player opponent = players.get(0) == player ? players.get(1) : players.get(0);

        List<Choice> deckChoices = new ArrayList<>();

        deckChoices.add(new Choice(
            1,
            "Clan Deck",
            "Draw a Clan card.",
            clanDeck.getRemainingCards() > 0
        ));

        deckChoices.add(new Choice(
            2,
            "Tactic Deck",
            "Draw a Tactic card.",
            tacticDeck.getRemainingCards() > 0
        ));

        if (!hasAvailableChoice(deckChoices)) {
            System.out.println("Both decks are empty. You cannot draw a card.");
            return;
        }

        GameMessage drawRequest = new GameMessage(
            MessageType.REQUEST,
            "Choose a deck to draw from (1 = Clan Deck, 2 = Tactic Deck).",
            new BoardState(battlefields, getDecksState()),
            GameDisplay.displayGame(
                battlefields, player, opponent, getDecksState()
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
            throw new IllegalStateException("The selected deck is empty.");
        }

        Card drawnCard = null;

        if (choice.getId() == 1) {
            drawnCard = clanDeck.drawCard();
        } else if (choice.getId() == 2) {
            drawnCard = tacticDeck.drawCard();
        } else {
            throw new IllegalStateException("Invalid deck choice.");
        }

        if (drawnCard != null) {
            player.addCard(drawnCard);
        }
    }

    @Override
    public List<DeckState> getDecksState() {
        List<DeckState> decksState = new ArrayList<>();

        decksState.add(clanDeck.getDeckState());
        decksState.add(tacticDeck.getDeckState());

        return decksState;
    }

    private List<Choice> getCardChoices(Player player) {
        List<Choice> choices = new ArrayList<>();

        int id = 1;

        for (Card card : player.getCards()) {

            boolean available = card.isPlayable(player, this);

            if (card instanceof TacticCard && lastTacticPlayer == player) {
                available = false;
            }

            choices.add(new Choice(
                id++,
                card.toString(),
                card.getDescription(),
                available
            ));
        }

        return choices;
    }

    @Override
    public Card drawCardFromDeck(int deckId) {

        if (deckId == 1) {
            return clanDeck.drawCard();
        }

        if (deckId == 2) {
            return tacticDeck.drawCard();
        }

        return null;
    }

    @Override
    public void returnCardToBottom(Card card) {

        if (card instanceof TacticCard) {
            tacticDeck.addCardToBottom(card);
        } else {
            clanDeck.addCardToBottom(card);
        }
    }

    @Override
    protected List<Card> getAvailableCards(Player claimant) {

        List<Card> availableCards = new ArrayList<>();

        // Add cards from both players' hands
        for (Player player : players) {
            availableCards.addAll(player.getCards());
        }

        // Add cards remaining in both decks
        availableCards.addAll(clanDeck.getCards());
        availableCards.addAll(tacticDeck.getCards());

        // Keep only cards that can contribute to a formation
        List<Card> formationCards = new ArrayList<>();

        for (Card card : availableCards) {
            if (card instanceof ClanCard || card instanceof EliteTroopCard) {
                formationCards.add(card);
            }
        }

        return formationCards;
    }
}
