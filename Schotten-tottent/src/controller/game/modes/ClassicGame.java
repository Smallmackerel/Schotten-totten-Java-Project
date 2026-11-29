package controller.game.modes;

import java.util.List;

import controller.game.Game;
import controller.game.factory.GameMode;
import model.player.Player;

public class ClassicGame extends Game{

    public ClassicGame(List<Player> players) {
        super(GameMode.CLASSIC, players);
        //TODO Auto-generated constructor stub
    }

    @Override
    public void play() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'play'");
    }
    
}
