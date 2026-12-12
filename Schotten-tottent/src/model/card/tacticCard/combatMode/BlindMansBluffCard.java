package model.card.tacticCard.combatMode;

import controller.game.Game;
import model.Battlefield;
import model.player.Player;

public class BlindMansBluffCard extends CombatModeCard {

    public BlindMansBluffCard() {
        super(
            "Only the sum of the cards is considered when comparing formations on this battlefield.",
            "Blind Man's Bluff"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }    
}
