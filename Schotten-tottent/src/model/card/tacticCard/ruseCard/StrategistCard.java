package model.card.tacticCard.ruseCard;

import controller.game.Game;
import model.player.Player;

public class StrategistCard extends RuseCard {

    public StrategistCard() {
        super(
            "Move one of your Clan cards from an unclaimed battlefield to another unclaimed battlefield, or discard it.",
            "Strategist"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
    
}
