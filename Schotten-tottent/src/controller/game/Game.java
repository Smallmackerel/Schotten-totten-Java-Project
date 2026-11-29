package controller.game;

import java.util.ArrayList;
import java.util.List;

import controller.game.factory.GameMode;
import model.Battlefield;
import model.player.Player;

public abstract class Game {

    protected GameMode gameMode;
    protected List<Battlefield> battlefields;
    protected List<Player> players;

    public Game(GameMode gameMode, List<Player> players){
        this.gameMode = gameMode;
        this.players = players;
        this.battlefields = new ArrayList<>();
    }

    public abstract void play();
}
