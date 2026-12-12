package model.card.tacticCard.eliteTroop;

import controller.game.Game;
import model.player.Player;

public class SpyCard extends EliteTroopCard {

    public SpyCard() {
        super(
            "This card has a value of 7. Choose its color when claiming a battlefield.",
            "Spy"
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
