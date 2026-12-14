package model.card.tacticCard.combatMode;

import controller.game.Game;
import model.battlefield.Battlefield;
import model.card.tacticCard.TacticCard;
import model.player.Player;

public abstract class CombatModeCard extends TacticCard {

    public CombatModeCard(String description, String name) {
        super(description, name);
    }

    public boolean isPlayable(Player player, Game game) {
        for (Battlefield battlefield : game.getBattlefields()) {
            if (battlefield.getOwner() == null) {
                return true;
            }
        }
        return false;
    }
    
}
