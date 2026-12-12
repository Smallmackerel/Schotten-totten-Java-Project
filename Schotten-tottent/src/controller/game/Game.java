package controller.game;

import java.util.ArrayList;
import java.util.List;

import controller.communication.DeckState;
import controller.game.factory.GameMode;
import model.Battlefield;
import model.card.Card;
import model.player.Player;
import model.player.PlayerSide;

public abstract class Game {

    protected GameMode gameMode;
    protected List<Battlefield> battlefields;
    protected List<Player> players;

    public Game(GameMode gameMode, List<Player> players){
        if (players == null || players.size() != 2) {
            throw new IllegalArgumentException("ClassicGame requires exactly 2 players.");
        }
        this.gameMode = gameMode;
        this.players = players;
        this.battlefields = new ArrayList<>();
    }

    public List<Battlefield> getBattlefields() {
        return battlefields;
    }

    public abstract List<DeckState> getDecksState();

    public List<Player> getPlayers() {
        return players;
    }

    public abstract void play();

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

    protected Player getPlayerBySide(PlayerSide side) {
        for (Player player : players) {
            if (player.getSide() == side) {
                return player;
            }
        }
        return null;
    }

    protected void verifyAllClaims() {

        for (Battlefield battlefield : battlefields) {
            verifyClaim(battlefield);
        }
    }

    protected abstract Player verifyClaim(Battlefield battlefield);

    protected abstract int[] getFormationStrength(List<Card> cards);

    protected abstract Player claimEarly(Battlefield battlefield);
}
