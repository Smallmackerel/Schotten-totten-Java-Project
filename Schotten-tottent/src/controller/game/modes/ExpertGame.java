package controller.game.modes;

import java.util.List;

import controller.communication.GameMessage;
import model.player.Player;

public class ExpertGame extends TacticGame{

    public ExpertGame(List<Player> players){
        super(players);
    }

    @Override
    public void play() {
        int skippedTurns = 0;

        while (!isGameOver()) {
            for (Player player : players) {

                verifyAllClaims(player);

                if (isGameOver()) break;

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

                GameMessage.incrementWorkflowId();

                drawCard(player);
            }
        }
    }    
}
