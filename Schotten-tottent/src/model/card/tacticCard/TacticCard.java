package model.card.tacticCard;

import controller.game.Game;
import model.card.Card;
import model.player.Player;

public abstract class TacticCard extends Card {

    private String name;

    public TacticCard(String description, String name) {
        super(description);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return getName();
    }

    @Override
    public abstract boolean isPlayable(Player player, Game game);

    @Override
    public abstract void applyEffect(Player player, Game game);
}
