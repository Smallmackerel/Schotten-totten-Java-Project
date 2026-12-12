package model.card.tacticCard.combatMode;

import controller.game.Game;
import model.Battlefield;
import model.player.Player;

public class MudFightCard extends CombatModeCard {

    public MudFightCard() {
        super(
            "Each player must play four cards on this battlefield instead of three.",
            "Mud Fight"
        );
    }

    @Override
    public void applyEffect(Player player, Game game) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyEffect'");
    }
}
