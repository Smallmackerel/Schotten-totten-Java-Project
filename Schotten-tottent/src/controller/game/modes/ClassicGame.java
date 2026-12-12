package controller.game.modes;

import java.util.ArrayList;
import java.util.Collections;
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
import model.Battlefield;
import model.card.Card;
import model.card.clanCard.ClanCard;
import model.card.clanCard.Colors;
import model.deck.ClanDeck;
import model.player.Player;
import model.player.PlayerSide;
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
        while(!isGameOver()){
            for (Player player : players) {
                Player opponent = players.get(0) == player ? players.get(1) : players.get(0);

                GameMessage request = new GameMessage(
                    MessageType.REQUEST,
                    "Please choose the card you want to play.",
                    new BoardState(battlefields, getDecksState()),
                    GameDisplay.displayGame(battlefields, player, opponent, getDecksState()), 
                    player.getCards(), 
                    getChoices(player)
                );

                PlayerResponse response = player.receive(request);

                if (response == null || response.getChoice() == null) {
                    throw new IllegalStateException(
                        "Invalid player response."
                    );
                }

                Choice choice = response.getChoice();

                Card card = player.getCardById(choice.getId());

                if (card == null) {
                    throw new IllegalStateException(
                        "Card not found in the player's hand."
                    );
                }
                
                player.removeCard(card);

                card.applyEffect(player, this);

                // Draw a new card if the deck is not empty
                Card drawnCard = clanDeck.drawCard();

                if (drawnCard != null) {
                    player.addCard(drawnCard);
                }

                verifyAllClaims();

                GameMessage.incrementWorkflowId();
            }
        }
    }

    public List<DeckState> getDecksState() {
        List<DeckState> decksState = new ArrayList<>();

        decksState.add(clanDeck.getDeckState());

        return decksState;
    }

    private List<Choice> getChoices(Player player) {
        List<Choice> choices = new ArrayList<>();
        int i = 1;
        for ( Card card : player.getCards()) {
            choices.add(new Choice(i++, card.toString(), card.getDescription(), true));
        }
        return choices;
    }

    private void verifyAllClaims() {

        for (Battlefield battlefield : battlefields) {
            verifyClaim(battlefield);
        }
    }

    private Player verifyClaim(Battlefield battlefield) {

        // Check whether the battlefield has already been claimed
        if (battlefield.getOwner() != null) {
            return null;
        }

        int maxCards = battlefield.getMaxCardsPerSide();

        List<Card> north = battlefield.getNorth();
        List<Card> south = battlefield.getSouth();

        boolean northFull = north.size() == maxCards;
        boolean southFull = south.size() == maxCards;

        // Neither side is complete
        if (!northFull && !southFull) {
            return null;
        }

        // Both sides are complete: normal claim
        if (northFull && southFull) {

            int[] northStrength = getFormationStrength(north);
            int[] southStrength = getFormationStrength(south);

            Player winner = null;

            if (northStrength[0] > southStrength[0]) {
                winner = getPlayerBySide(PlayerSide.NORTH);
            } else if (northStrength[0] < southStrength[0]) {
                winner = getPlayerBySide(PlayerSide.SOUTH);
            } else if (northStrength[1] > southStrength[1]) {
                winner = getPlayerBySide(PlayerSide.NORTH);
            } else if (northStrength[1] < southStrength[1]) {
                winner = getPlayerBySide(PlayerSide.SOUTH);
            } else {
                winner = battlefield.getFirstCompletedSide();
            }

            battlefield.setOwner(winner);
            return winner;
        }

        // Only one side is complete: early claim
        return claimEarly(battlefield);
    }

    private Player getPlayerBySide(PlayerSide side) {
        for (Player player : players) {
            if (player.getSide() == side) {
                return player;
            }
        }
        return null;
    }

    private int[] getFormationStrength(List<Card> cards) {

        if (cards == null || cards.isEmpty()) {
            throw new IllegalArgumentException("The formation is empty.");
        }

        List<ClanCard> clanCards = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        int sum = 0;

        // Check card types and retrieve their values
        for (Card card : cards) {

            if (!(card instanceof ClanCard clanCard)) {
                throw new IllegalArgumentException(
                    "A non-ClanCard is present in Classic mode."
                );
            }

            clanCards.add(clanCard);
            values.add(clanCard.getValue());
            sum += clanCard.getValue();
        }

        // Sort values in ascending order
        Collections.sort(values);

        // Check whether all cards have the same color
        boolean sameColor = true;
        Colors firstColor = clanCards.get(0).getColor();

        for (ClanCard card : clanCards) {
            if (card.getColor() != firstColor) {
                sameColor = false;
                break;
            }
        }

        // Check whether all cards have the same value
        boolean sameValue = true;
        int firstValue = values.get(0);

        for (int value : values) {
            if (value != firstValue) {
                sameValue = false;
                break;
            }
        }

        // Check whether the values are consecutive
        boolean straight = true;

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) != values.get(i - 1) + 1) {
                straight = false;
                break;
            }
        }

        // Determine the formation rank
        int rank;

        if (sameColor && straight) {
            rank = 5; // Straight flush
        } else if (sameValue) {
            rank = 4; // Three of a kind
        } else if (sameColor) {
            rank = 3; // Flush
        } else if (straight) {
            rank = 2; // Straight
        } else {
            rank = 1; // Sum
        }

        return new int[]{rank, sum};
    }

    private Player claimEarly(Battlefield battlefield) {

        List<Card> north = battlefield.getNorth();
        List<Card> south = battlefield.getSouth();

        int maxCards = battlefield.getMaxCardsPerSide();

        Player claimant = null;
        List<Card> claimantCards;
        List<Card> opponentCards;

        // Determine which side completed its formation
        if (north.size() == maxCards && south.size() < maxCards) {

            claimant = getPlayerBySide(PlayerSide.NORTH);
            claimantCards = north;
            opponentCards = south;

        } else if (south.size() == maxCards && north.size() < maxCards) {

            claimant = getPlayerBySide(PlayerSide.SOUTH);
            claimantCards = south;
            opponentCards = north;

        } else {
            return null;
        }

        int[] claimantStrength = getFormationStrength(claimantCards);

        List<ClanCard> unseenCards = getUnseenClanCards();

        boolean opponentCanBeat = canOpponentBeat(
            new ArrayList<>(opponentCards),
            unseenCards,
            maxCards - opponentCards.size(),
            0,
            claimantStrength
        );

        if (!opponentCanBeat) {
            battlefield.setOwner(claimant);
            return claimant;
        }

        return null;
    }

    private List<ClanCard> getUnseenClanCards() {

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

        List<ClanCard> unseenCards = new ArrayList<>();

        // Generate all 54 possible cards
        for (Colors color : Colors.values()) {
            for (int value = 1; value <= 9; value++) {

                ClanCard card = new ClanCard("", value, color);

                if (!unavailableCards.contains(card)) {
                    unseenCards.add(card);
                }
            }
        }

        return unseenCards;
    }

    
    private boolean canOpponentBeat(
        List<Card> opponentCards,
        List<ClanCard> unseenCards,
        int neededCards,
        int startIndex,
        int[] playerStrength
    ) {

        // The opponent now has a complete formation
        if (neededCards == 0) {

            int[] opponentStrength = getFormationStrength(opponentCards);

            // Compare formation ranks
            if (opponentStrength[0] > playerStrength[0]) {
                return true;
            }

            if (opponentStrength[0] < playerStrength[0]) {
                return false;
            }

            // Compare formation sums
            return opponentStrength[1] > playerStrength[1];
        }

        for (int i = startIndex; i <= unseenCards.size() - neededCards; i++) {

            opponentCards.add(unseenCards.get(i));

            if (canOpponentBeat(
                opponentCards,
                unseenCards,
                neededCards - 1,
                i + 1,
                playerStrength
            )) {
                opponentCards.remove(opponentCards.size() - 1);
                return true;
            }

            opponentCards.remove(opponentCards.size() - 1);
        }

        return false;
    }

    private boolean isGameOver() {
        for (Player player : players) {
            int claimedCount = 0;
            int consecutiveCount = 0;

            for (Battlefield battlefield : battlefields) {
                if (battlefield.getOwner() == player) {
                    claimedCount++;
                    consecutiveCount++;
                } else {
                    consecutiveCount = 0;
                }

                // Condition 1: Own 5 battlefields
                if (claimedCount >= 5) {
                    System.out.println("Player " + player.getName() + " has won!");
                    return true;
                }

                // Condition 2: Own 3 consecutive battlefields
                if (consecutiveCount >= 3) {
                    System.out.println("Player " + player.getName() + " has won!");
                    return true;
                }
            }
        }

        return false;
    }

}
