package model.card.tacticCard.eliteTroop;

import controller.game.Game;
import model.player.Player;

public class ShieldBearerCard extends EliteTroopCard {

    public ShieldBearerCard() {
        super(
            "Choose the color and a value between 1 and 3 when claiming a battlefield.",
            "Shield Bearer"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }

    @Override
    public boolean isPlayable(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isPlayable'");
    }
    
}
