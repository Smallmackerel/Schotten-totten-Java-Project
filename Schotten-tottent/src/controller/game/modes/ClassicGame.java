package controller.game.modes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
import model.card.clanCard.Colors;
import model.deck.ClanDeck;
import model.player.Player;
import view.GameDisplay;

public class ClassicGame extends Game{

    private static final int BATTLEFIELD_COUNT = 9;
    private static final int INITIAL_HAND_SIZE = 6;
    private final ClanDeck clanDeck = new ClanDeck();

    public ClassicGame(List<Player> players) {
        super(GameMode.CLASSIC, players);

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

    public void play() {
        int skippedTurns = 0;
        while(!isGameOver()){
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

        return true;
    }

    protected void drawCard(Player player) {

        if (player.getCards().size() >= INITIAL_HAND_SIZE) {
            System.out.println("Your hand is full. You cannot draw another card.");
            return;
        }

        // Draw a new card if the deck is not empty
        Card drawnCard = clanDeck.drawCard();

        if (drawnCard != null) {
            player.addCard(drawnCard);
        }
    }

    public List<DeckState> getDecksState() {
        List<DeckState> decksState = new ArrayList<>();

        decksState.add(clanDeck.getDeckState());

        return decksState;
    }

    private List<Choice> getCardChoices(Player player) {
        List<Choice> choices = new ArrayList<>();
        int i = 1;
        for ( Card card : player.getCards()) {
            choices.add(new Choice(i++, card.toString(), card.getDescription(), true));
        }
        return choices;
    }

    @Override
    protected List<Card> getAvailableCards(Player claimant) {

        Set<ClanCard> unavailableCards = new HashSet<>();

        // Cards already placed on all battlefields
        for (Battlefield battlefield : battlefields) {

            for (Card card : battlefield.getNorth()) {
                if (card instanceof ClanCard clanCard) {
                    unavailableCards.add(clanCard);
                }
            }

            for (Card card : battlefield.getSouth()) {
                if (card instanceof ClanCard clanCard) {
                    unavailableCards.add(clanCard);
                }
            }
        }

        List<Card> availableCards = new ArrayList<>();

        // Generate all 54 possible cards
        for (Colors color : Colors.values()) {
            for (int value = 1; value <= 9; value++) {

                ClanCard card = new ClanCard("", value, color);

                if (!unavailableCards.contains(card)) {
                    availableCards.add(card);
                }
            }
        }

        return availableCards;
    }
    
    @Override
    public Card drawCardFromDeck(int deckId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'drawCardFromDeck'");
    }

    @Override
    public void returnCardToBottom(Card card) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'returnCardToBottom'");
    }
}
