package controller.game;

import java.util.ArrayList;
import java.util.List;

import controller.communication.Choice;
import controller.communication.DeckState;
import controller.game.factory.GameMode;
import model.battlefield.Battlefield;
import model.card.Card;
import model.player.Player;
import model.player.PlayerSide;

public abstract class Game {

    protected GameMode gameMode;
    protected List<Battlefield> battlefields;
    protected List<Player> players;

    public Game(GameMode gameMode, List<Player> players){
        if (players == null || players.size() != 2) {
            throw new IllegalArgumentException("A game requires exactly 2 players.");
        }
        this.gameMode = gameMode;
        this.players = players;
        this.battlefields = new ArrayList<>();
    }

    public abstract void play();

    protected abstract void drawCard(Player player);

    public abstract Card drawCardFromDeck(int deckId);

    public abstract void returnCardToBottom(Card card);

    protected abstract boolean playCard(Player player);

    public abstract List<DeckState> getDecksState();

    public List<Battlefield> getBattlefields() {
        return battlefields;
    }

    public List<Player> getPlayers() {
        return players;
    }

    protected Player getPlayerBySide(PlayerSide side) {
        for (Player player : players) {
            if (player.getSide() == side) {
                return player;
            }
        }
        return null;
    }

    protected boolean hasAvailableChoice(List<Choice> choices) {
        for (Choice choice : choices) {
            if (choice.isAvailable()) {
                return true;
            }
        }
        return false;
    }

    protected boolean isGameOver() {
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

                if (claimedCount >= 5 || consecutiveCount >= 3) {
                    System.out.println("Player " + player.getName() + " has won!");
                    return true;
                }
            }
        }

        return false;
    }


    protected Player verifyClaim(Battlefield battlefield, Player player) {

        if (battlefield.getOwner() != null) {
            return null;
        }

        Player winner;

        if (battlefield.isReadyToDetermineWinner()) {

            winner = battlefield.determineWinner(
                getPlayerBySide(PlayerSide.NORTH),
                getPlayerBySide(PlayerSide.SOUTH)
            );

        } else {

            List<Card> availableCards = getAvailableCards(player);

            winner = battlefield.determineEarlyWinner(
                player,
                availableCards
            );
        }

        if (winner == player) {
            battlefield.setOwner(winner);
            return winner;
        }

        return null;
    }

    protected abstract List<Card> getAvailableCards(Player claimant);

    protected void verifyAllClaims(Player currentPlayer) {
        for (Battlefield battlefield : battlefields) {
            verifyClaim(battlefield, currentPlayer);
        }
    }

}
