package model.card.tacticCard.eliteTroop;

import controller.game.Game;
import model.player.Player;

public class JokerCard extends EliteTroopCard {

    public JokerCard() {
        super(
            "Choose the color and value of this card when claiming a battlefield.",
            "Joker"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
    
}
