package model.card.tacticCard;

import controller.game.Game;
import model.card.Card;
import model.player.Player;

public class TacticCard extends Card {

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
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
}
