package model.card;

import controller.game.Game;
import model.player.Player;

public abstract class Card {

    private String description;
 
    protected Card(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public abstract boolean isPlayable(Player player, Game game);

    public abstract void applyEffect(Player player, Game game);
}
