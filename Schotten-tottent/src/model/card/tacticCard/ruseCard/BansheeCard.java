package model.card.tacticCard.ruseCard;

import controller.game.Game;
import model.player.Player;

public class BansheeCard extends RuseCard {

    public BansheeCard() {
        super(
            "Discard one of your opponent's Clan cards from an unclaimed battlefield.",
            "Banshee"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
    
}
