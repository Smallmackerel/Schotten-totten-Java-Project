package model.card.tacticCard.ruseCard;

import controller.game.Game;
import model.player.Player;

public class TraitorCard extends RuseCard {

    public TraitorCard() {
        super(
            "Take one of your opponent's Clan cards from an unclaimed battlefield and place it on one of your unclaimed battlefields.",
            "Traitor"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
    
}
