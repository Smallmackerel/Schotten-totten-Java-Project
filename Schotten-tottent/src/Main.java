import java.util.ArrayList;
import java.util.List;

import controller.game.Game;
import controller.game.factory.GameFactory;
import controller.game.factory.GameMode;
import model.player.ai.RandomAIPlayer;
import model.player.HumanPlayer;
import model.player.Player;
import model.player.PlayerSide;

public class Main {
    public static void main(String[] args) {
        List<Player> players = new ArrayList<>();
        players.add(new HumanPlayer("mohamed", PlayerSide.NORTH));
        players.add(new RandomAIPlayer("jean", PlayerSide.SOUTH));
        Game game = GameFactory.createGame(GameMode.CLASSIC, players);

        game.play();
    } 
}
